# ETAP 1: build Reacta (Vite)
FROM node:22-alpine AS build
WORKDIR /app
COPY package.json ./
# --legacy-peer-deps: obejście błędu npm 10 "reading edgesOut" (npm/cli#8261)
RUN npm install --legacy-peer-deps
COPY . .
RUN npm run build

# ETAP 2: nginx serwuje pliki i przekierowuje /api oraz /ws na backend
FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 80
