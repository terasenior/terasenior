# Versionado de Terasenior

La versión visible de la aplicación se define en `APP_VERSION`, en `shared/src/commonMain/kotlin/com/terapia/terasenior/App.kt`, y se consulta en el menú «Acerca de Terasenior».

En cada publicación que cambie la aplicación, actualiza esa única versión antes de desplegar. Usa el formato `mayor.menor.corrección`: incrementa corrección para arreglos, menor para mejoras o funcionalidades compatibles y mayor para cambios incompatibles. Al incrementar menor o mayor, reinicia los componentes posteriores a cero. Mantén el mismo número al reintentar un despliegue del mismo código.
