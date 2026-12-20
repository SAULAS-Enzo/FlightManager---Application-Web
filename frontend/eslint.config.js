import js from '@eslint/js';
import globals from 'globals';

export default [
    {
        ignores: ['dist/**', 'node_modules/**'],
    },
    {
        files: ['**/*.{js,jsx}'],
        languageOptions: {
            ecmaVersion: 'latest',
            sourceType: 'module',
            globals: {
                ...globals.browser,
            },
            parserOptions: {
                ecmaFeatures: {
                    jsx: true,
                },
            },
        },
        rules: {
            ...js.configs.recommended.rules,
            // Aucun import ni variable locale inutilisés
            'no-unused-vars': [
                'error',
                {
                    vars: 'all',
                    args: 'after-used',
                    argsIgnorePattern: '^_',
                    ignoreRestSiblings: true,
                },
            ],
            // Interdiction des wildcard imports (import * as ...)
            'no-restricted-syntax': [
                'error',
                {
                    selector: 'ImportNamespaceSpecifier',
                    message:
                        'Les wildcard imports (import * as ...) sont interdits : importez explicitement les éléments nécessaires.',
                },
            ],
            // Interdiction des blocs catch vides
            'no-empty': ['error', { allowEmptyCatch: false }],
            // Interdiction des imports dupliqués
            'no-duplicate-imports': 'error',
        },
    },
];
