# Static frontend container: Nginx serves the journal page and its CSS/JavaScript.
FROM nginx:alpine
COPY index.html styles.css app.js /usr/share/nginx/html/
EXPOSE 80
