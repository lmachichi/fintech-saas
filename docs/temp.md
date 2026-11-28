je veux que mon CSS commence par :root avec les couleurs du thème sombre

$ grep -n -A35 'data-theme="dark"' frontend/assets/css/style.css
57:[data-theme="dark"] {
58-    color-scheme: dark;
59-
60-    --color-primary: #60a5fa;
61-    --color-primary-hover: #93c5fd;
62-
63-    --color-secondary: #94a3b8;
64-    --color-success: #4ade80;
65-    --color-danger: #f87171;
66-    --color-warning: #fbbf24;
67-    --color-info: #22d3ee;
68-
69-    --color-background: #0f172a;
70-    --color-surface: #1e293b;
71-    --color-surface-secondary: #334155;
72-
73-    --color-text: #f1f5f9;
74-    --color-text-secondary: #94a3b8;
75-
76-    --color-border: #334155;
77-    --shadow-card: 0 4px 12px rgba(0, 0, 0, 0.2);
78-}
79-
80-/* ========================================
81-3. RESET ET STYLES GLOBAUX
82-======================================== */
83-
84-* {
85-    margin: 0;
86-    padding: 0;
87-    box-sizing: border-box;
88-}
89-
90-html {
91-    min-height: 100%;
92-}

slmac@BOOK-MOOTJTIFF5 MINGW64 /e/Backend/SaaS/FinTech/Cash Flow V1/Cash Flow V1.6.0 - 2711 -  Fix Mobile PWA (main)
$ find frontend/assets -maxdepth 3 -type f | sort
frontend/assets/css/accounts.css
frontend/assets/css/budgets.css
frontend/assets/css/categories.css
frontend/assets/css/dashboard.css
frontend/assets/css/login.css
frontend/assets/css/reports.css
frontend/assets/css/style.css
frontend/assets/css/transaction.css
frontend/assets/js/accounts.js
frontend/assets/js/api.js
frontend/assets/js/app.js
frontend/assets/js/auth.js
frontend/assets/js/budgets.js
frontend/assets/js/categories.js
frontend/assets/js/dashboard.js
frontend/assets/js/reports.js
frontend/assets/js/transactions.js