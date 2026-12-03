FROM node:22-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm install --legacy-peer-deps --no-audit --no-fund
COPY . .
ENV NODE_OPTIONS="--max-old-space-size=1024"
RUN npm run build -- --configuration production && \
    mkdir -p /app/out && \
    if [ -f /app/dist/oficina/browser/browser/index.html ]; then \
      cp -r /app/dist/oficina/browser/browser/* /app/out/; \
    else \
      cp -r /app/dist/oficina/browser/* /app/out/; \
    fi

FROM nginx:alpine
RUN rm -rf /usr/share/nginx/html/*
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/out /usr/share/nginx/html
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
