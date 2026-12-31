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
                // Couvre notamment /api/utilisateur/** et /api/encyclopedie/uploads/**
                target: 'http://127.0.0.1:8080',
                changeOrigin: true
            },
            '/encyclopedie': {
                target: 'http://127.0.0.1:8080',
                changeOrigin: true
            }
        }
    }
})
