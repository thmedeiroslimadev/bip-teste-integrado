package com.example.backend.infrastructure.web;

import com.example.backend.application.dto.BeneficioResponseDTO;
import com.example.backend.application.dto.CreateBeneficioRequestDTO;
import com.example.backend.application.dto.TransferRequestDTO;
import com.example.backend.application.dto.TransferResponseDTO;
import com.example.backend.application.usecases.CreateBeneficioUseCase;
import com.example.backend.application.usecases.GetBeneficioByIdUseCase;
import com.example.backend.application.usecases.ListAllBeneficiosUseCase;
import com.example.backend.application.usecases.TransferBetweenBeneficiosUseCase;
import com.example.backend.domain.repositories.BeneficioRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

@RestController
@RequestMapping("/api/v1/beneficios")
@CrossOrigin(origins = "*")
@Tag(name = "Benefícios", description = "API para gerenciamento de benefícios e transferências")
public class BeneficioRestController {
    
    private final ListAllBeneficiosUseCase listAllBeneficiosUseCase;
    private final GetBeneficioByIdUseCase getBeneficioByIdUseCase;
    private final CreateBeneficioUseCase createBeneficioUseCase;
    private final TransferBetweenBeneficiosUseCase transferBetweenBeneficiosUseCase;
    private final BeneficioRepository beneficioRepository;

    public BeneficioRestController(
            ListAllBeneficiosUseCase listAllBeneficiosUseCase,
            GetBeneficioByIdUseCase getBeneficioByIdUseCase,
            CreateBeneficioUseCase createBeneficioUseCase,
            TransferBetweenBeneficiosUseCase transferBetweenBeneficiosUseCase,
            BeneficioRepository beneficioRepository) {
        this.listAllBeneficiosUseCase = listAllBeneficiosUseCase;
        this.getBeneficioByIdUseCase = getBeneficioByIdUseCase;
        this.createBeneficioUseCase = createBeneficioUseCase;
        this.transferBetweenBeneficiosUseCase = transferBetweenBeneficiosUseCase;
        this.beneficioRepository = beneficioRepository;
    }

    @Operation(
        summary = "Listar todos os benefícios",
        description = "Retorna uma lista com todos os benefícios cadastrados no sistema"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso"),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor", 
                     content = @Content(schema = @Schema(implementation = Map.class)))
    })
    @GetMapping
    public ResponseEntity<List<BeneficioResponseDTO>> listBeneficios() {
        List<BeneficioResponseDTO> beneficios = listAllBeneficiosUseCase.execute();
        return ResponseEntity.ok(beneficios);
    }

    @Operation(
        summary = "Buscar benefício por ID",
        description = "Retorna os detalhes de um benefício específico pelo seu identificador"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Benefício encontrado"),
        @ApiResponse(responseCode = "404", description = "Benefício não encontrado",
                     content = @Content(schema = @Schema(implementation = Map.class))),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor",
                     content = @Content(schema = @Schema(implementation = Map.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<BeneficioResponseDTO> getBeneficio(
            @Parameter(description = "ID do benefício", required = true, example = "1")
            @PathVariable("id") Long id) {
        BeneficioResponseDTO beneficio = getBeneficioByIdUseCase.execute(id);
        return ResponseEntity.ok(beneficio);
    }

    @Operation(
        summary = "Criar novo benefício",
        description = "Cria um novo benefício no sistema com os dados fornecidos"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Benefício criado com sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos",
                     content = @Content(schema = @Schema(implementation = Map.class))),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor",
                     content = @Content(schema = @Schema(implementation = Map.class)))
    })
    @PostMapping
    public ResponseEntity<BeneficioResponseDTO> createBeneficio(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Dados do novo benefício",
                required = true
            )
            @RequestBody CreateBeneficioRequestDTO request) {
        BeneficioResponseDTO beneficio = createBeneficioUseCase.execute(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(beneficio);
    }

    @Operation(
        summary = "Realizar transferência entre benefícios",
        description = "Transfere um valor de um benefício de origem para um benefício de destino. " +
                     "A operação valida saldo suficiente e garante a integridade da transação."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Transferência realizada com sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos (benefícios iguais, valor inválido, saldo insuficiente)",
                     content = @Content(schema = @Schema(implementation = Map.class))),
        @ApiResponse(responseCode = "404", description = "Benefício de origem ou destino não encontrado",
                     content = @Content(schema = @Schema(implementation = Map.class))),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor",
                     content = @Content(schema = @Schema(implementation = Map.class)))
    })
    @PostMapping("/transfer")
    public ResponseEntity<TransferResponseDTO> transfer(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Dados da transferência (IDs de origem/destino e valor)",
                required = true
            )
            @RequestBody TransferRequestDTO request) {
        TransferResponseDTO response = transferBetweenBeneficiosUseCase.execute(request);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Verificar saúde do sistema",
        description = "Retorna o status de saúde do backend e da conexão com o EJB/WildFly. " +
                     "Útil para monitoramento e health checks."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Status retornado com sucesso")
    })
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new LinkedHashMap<>();
        response.put("status", "UP");
        
        try {
            boolean ejbAvailable = beneficioRepository.isAvailable();
            response.put("ejb", ejbAvailable ? "UP" : "DOWN");
            response.put("wildfly", ejbAvailable ? "UP" : "DOWN");
            response.put("message", ejbAvailable 
                ? "Backend API e EJB estão disponíveis" 
                : "Backend UP, mas EJB/WildFly estão indisponíveis");
        } catch (Exception e) {
            response.put("ejb", "DOWN");
            response.put("wildfly", "DOWN");
            response.put("message", "Backend UP, mas EJB/WildFly estão indisponíveis: " + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }
}

