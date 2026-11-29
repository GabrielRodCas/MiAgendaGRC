# MiAgenda - Migración a Jetpack Compose

Este proyecto ha sido migrado de Android Views (XML) a Jetpack Compose de forma gradual, manteniendo intacta la capa de datos (SQLite y AWS DynamoDB) y la navegación entre Activities.

## 📸 Capturas de pantalla

### Antes (Views - Práctica 2)
*(Arrastra aquí las capturas de la app original)*
- **Lista:** <img width="360" height="802" alt="PantallaPrincipal" src="https://github.com/user-attachments/assets/3ced5c1e-3b92-4e9a-b06b-bd179ceb3efb" />
- **Formulario:** <img width="360" height="787" alt="PantallaFormulario" src="https://github.com/user-attachments/assets/758efd3a-fe06-4234-b4a7-edba09403f63" />
- **Detalle:** <img width="366" height="800" alt="PantallaDetalle" src="https://github.com/user-attachments/assets/fcbf8980-9fa4-4561-aeb6-eda9ad534186" />

### Después (Compose - Práctica 3)
*(Arrastra aquí las capturas actuales con el nuevo diseño Compose)*
- **Lista:** <img width="393" height="850" alt="image" src="https://github.com/user-attachments/assets/21be90b9-89d9-4567-a00f-733286c23e82" />
- **Detalle:** <img width="379" height="821" alt="image" src="https://github.com/user-attachments/assets/c22c8790-741a-4d76-90d8-273bb0b726dd" />

## 📊 Resumen de la migración
* **Líneas eliminadas:** Se eliminaron archivos como `ContactoAdapter.kt`, `item_contacto.xml` y `activity_contacto_detalle.xml`, reduciendo drásticamente el código repetitivo.
* **Tests:** Se han añadido 3 tests de UI con `createComposeRule` (en `androidTest`) que verifican la representación de la lista, el estado vacío y los clics.

## 🧠 Decisiones tomadas (para la defensa)

1. **Interoperabilidad con `ComposeView`:**
   Mantuvimos las Activities existentes (`MainActivity`, `ContactoDetalleActivity`) y sustituimos sus layouts XML por `ComposeView`. Esto permitió una migración gradual, manteniendo la navegación con `Intent` y la lógica de persistencia intactas.

2. **Uso de `rememberSaveable` en el detalle:**
   En la pantalla de detalle, usamos `rememberSaveable` para que los textos editables no se pierdan si el usuario gira la pantalla, sobreviviendo así a los cambios de configuración de Android.

3. **State Hoisting (elevación del estado):**
   El composable `ContactosScreen` es totalmente *stateless* (no conoce al ViewModel ni a la base de datos). Recibe la lista de contactos por parámetro y emite eventos (`onContactoClick`, `onEditarClick`, etc.). Esto permite testear la UI de forma aislada y separar la lógica de negocio.

## 🛠️ Tecnologías usadas
* Jetpack Compose (BOM 2026.09.00)
* Material 3
* `LazyColumn` para listas eficientes
* JUnit 4 y Compose UI Test (para los tests de instrumentación)
* SQLite y AWS (Lambda + DynamoDB) para persistencia híbrida.
