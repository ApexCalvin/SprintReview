# Shared Node image with the React and Vite build dependencies.
FROM node:22-alpine AS frontend-base
WORKDIR /app
COPY package*.json ./
RUN npm install

# Development container: Vite serves the app and watches mounted source files.
FROM frontend-base AS development
COPY . .
EXPOSE 5173
CMD ["npm", "run", "dev", "--", "--host", "0.0.0.0"]

# Build the optimized React bundle for the production Nginx image.
FROM frontend-base AS build
COPY . .
RUN npm run build

# Production container: Nginx serves the Vite-generated static bundle.
FROM nginx:alpine AS production
COPY --from=build /app/dist/ /usr/share/nginx/html/
EXPOSE 80
