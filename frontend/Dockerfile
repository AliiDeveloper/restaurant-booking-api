# Stage 1: compile Angular to static files
FROM node:24-alpine AS build
WORKDIR /app
# Copied first, so that npm ci only runs again when the dependencies change
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
RUN npm run build

# Stage 2: serve them with nginx
FROM nginx:alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/frontend/browser /usr/share/nginx/html
