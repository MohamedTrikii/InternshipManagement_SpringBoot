// Configuration du client CSR.
// Le CSR et l'API sont deux serveurs séparés : c'est ici, et seulement ici, que le client
// connaît l'adresse et le port de l'API (server.port dans application.properties).
// En retour, l'API doit autoriser l'adresse de ce client : cors.origines dans application.properties.
window.API_URL = 'http://localhost:8080';
