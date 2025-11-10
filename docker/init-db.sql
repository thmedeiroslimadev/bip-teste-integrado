-- Script de inicialização do banco de dados PostgreSQL
-- Executado automaticamente quando o container é criado

-- Criar schema se não existir
CREATE SCHEMA IF NOT EXISTS public;

-- Criar tabela beneficio
CREATE TABLE IF NOT EXISTS public.beneficio (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    descricao VARCHAR(255),
    valor NUMERIC(19, 2) NOT NULL CHECK (valor >= 0),
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Criar índices
CREATE INDEX IF NOT EXISTS idx_beneficio_nome ON public.beneficio(nome);
CREATE INDEX IF NOT EXISTS idx_beneficio_ativo ON public.beneficio(ativo);

-- Inserir dados iniciais
INSERT INTO public.beneficio (nome, descricao, valor, ativo) VALUES
    ('Benefício A', 'Primeiro benefício de teste', 1000.00, true),
    ('Benefício B', 'Segundo benefício de teste', 500.00, true),
    ('Benefício C', 'Terceiro benefício de teste', 1500.00, true)
ON CONFLICT DO NOTHING;

-- Grant permissions
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO postgres;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO postgres;

-- Log
SELECT 'Database initialized successfully!' AS message;

