import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
    plugins: [react()],
    resolve: {
        extensions: ['.js', '.jsx']
    },
    server: {
        proxy: {
            '/req': {
                target: 'http://127.0.0.1:8080',
                changeOrigin: true
            },
            '/api': {
                target: 'http://127.0.0.1:8080',
                changeOrigin: true
            },
            '/uploads': {
                target: 'http://127.0.0.1:8080',
                changeOrigin: true,
                // Ré-encode proprement les caractères accentués (ex: Altimétrie.pdf -> Altim%C3%A9trie.pdf) pour Tomcat
                rewrite: (path) => encodeURI(decodeURI(path))
            }
        }
    }
})
