# Stage 1: Build
FROM node:16-alpine AS build

WORKDIR /app

# Copiar package files (para cache de dependências)
COPY package*.json ./

# Instalar dependências (layer cacheável)
RUN npm ci --silent --legacy-peer-deps

# Copiar código fonte
COPY . .

# Build da aplicação em modo produção
RUN npm run build -- --configuration production --output-path=dist/frontend

# Stage 2: Serve com Nginx
FROM nginx:1.25-alpine

# Copiar configuração customizada do Nginx
COPY nginx.conf /etc/nginx/nginx.conf

# Copiar arquivos buildados
COPY --from=build /app/dist/frontend /usr/share/nginx/html

# Expor porta
EXPOSE 80

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=10s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost/health || exit 1

# Nginx roda como daemon off por padrão
CMD ["nginx", "-g", "daemon off;"]

