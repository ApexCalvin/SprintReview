# Static frontend container: Nginx serves the journal page and its CSS/JavaScript.
FROM nginx:alpine
COPY index.html styles.css app.js /usr/share/nginx/html/
COPY assets/ /usr/share/nginx/html/assets/
EXPOSE 80
