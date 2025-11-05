# ---------- Build stage ----------
FROM node:22-alpine AS build
WORKDIR /app

# Copy manifests first for better caching
COPY package*.json ./

# Install deps INCLUDING devDependencies (tailwind/postcss/autoprefixer)
# If lockfile exists, use ci; if it fails or you don't have a lock, fallback.
RUN npm ci --include=dev || npm install --include=dev

# Copy the rest of the project
COPY . .

# Build Vite
RUN npm run build

# ---------- Runtime ----------
FROM nginx:alpine
COPY --from=build /app/dist /usr/share/nginx/html

# SPA fallback
RUN printf 'server {\n\
  listen 80;\n\
  root /usr/share/nginx/html;\n\
  index index.html;\n\
  location / { try_files $uri /index.html; }\n\
}\n' > /etc/nginx/conf.d/default.conf
