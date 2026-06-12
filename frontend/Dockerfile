FROM node:20-alpine AS build
WORKDIR /app

# Copy package.json (and package-lock.json if it exists — the * wildcard handles both cases)
COPY package*.json ./

# npm install generates package-lock.json if missing, then installs dependencies.
# Once generated, Docker caches this layer — only re-runs when package.json changes.
RUN npm install --quiet

COPY . .
RUN npm run build -- --configuration production

FROM nginx:1.25-alpine
WORKDIR /usr/share/nginx/html
COPY --from=build /app/dist/frontend/browser ./
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
