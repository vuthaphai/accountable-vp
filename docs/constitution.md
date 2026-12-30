# Accountable Constitution

1. The application is local-first and must work without internet access.
2. Persistent browser data is not acceptable as the system of record; backend storage owns all data.
3. Every change must survive refresh and restart.
4. Deletion must require confirmation and explain linked-record impact.
5. Pipeline stage changes and card ordering must persist atomically.
6. Dashboard figures must derive from persisted records, not static UI values.
7. Use popular maintained libraries instead of custom implementations.
8. Keep the UI desktop-first and light-mode.
9. Tests must use isolated databases and never modify user data.
10. Plain business language and the Accountable brand take priority over generic UI styles.
