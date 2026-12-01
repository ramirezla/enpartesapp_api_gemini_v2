# 🔐 Guía de Configuración de Credenciales en Google Cloud Console - AutoPeritajeIA

**Propósito:** Este documento registra el procedimiento paso a paso para configurar las credenciales de autenticación del **Android Credential Manager** y **Google Sign-In** para la aplicación `com.ehome.autoperitajeia`.

---

## 🔑 1. Obteniendo la Huella Digital SHA-1 del Certificado

Para vincular la aplicación Android Studio con la consola de Google Cloud, se requiere la huella digital **SHA-1** del certificado de desarrollo (`debug.keystore`).

### 📌 Datos Obtenidos del Proyecto:
- **Alias:** `androiddebugkey`
- **Huella SHA-1:** `BD:C6:8C:1C:BA:BD:16:56:0B:90:F4:08:E1:19:A4:AA:87:4C:17:34`
- **Huella SHA-256:** `14:E4:F1:B4:84:16:50:D4:30:57:F1:0F:90:96:7B:9E:54:6F:36:E9:4C:C9:BD:EC:76:C0:33:36:0A:A6:47:06`

---

## 🌐 2. Pasos de Configuración en Google Cloud Console

**Proyecto en Cloud Console:** `Gemini API`  
**ID del Proyecto:** `gen-lang-client-0510068999`  
**Número de Proyecto:** `899023832983`

### 📍 Paso 1: Entrar a la sección de Credenciales
1. Ingresar a **[Google Cloud Console](https://console.cloud.google.com/)** con la cuenta del desarrollador.
2. En el recuadro de **Acceso Rápido** del panel principal, hacer clic en la tarjeta **APIs y servicios**.

### 📍 Paso 2: Configurar la Pantalla de Consentimiento de OAuth
1. En el menú lateral izquierdo, hacer clic en **Pantalla de consentimiento de OAuth**.
2. Seleccionar **User Type: Externo** (External) ➔ presionar **Crear**.
3. Completar el **Nombre de la app:** `AutoPeritajeIA`.
4. Seleccionar el correo electrónico de asistencia del desarrollador.
5. Hacer clic en **Guardar y Continuar** en todos los pasos hasta finalizar.

### 📍 Paso 3: Crear el ID de Cliente de OAuth para la App Android
1. En el menú lateral izquierdo, hacer clic en **Credenciales**.
2. En la parte superior, presionar **+ CREAR CREDENCIALES** ➔ seleccionar **ID de cliente de OAuth**.
3. En **Tipo de aplicación**, seleccionar **Android**.
4. **Nombre del paquete:** `com.ehome.autoperitajeia`
5. **Huella digital SHA-1:** Pagar la huella obtenida:  
   `BD:C6:8C:1C:BA:BD:16:56:0B:90:F4:08:E1:19:A4:AA:87:4C:17:34`
6. Presionar **Crear**.

### 📍 Paso 4: Crear el ID de Cliente para la Aplicación Web (Servidor / Credential Manager)
1. Nuevamente en la parte superior, presionar **+ CREAR CREDENCIALES** ➔ seleccionar **ID de cliente de OAuth**.
2. En **Tipo de aplicación**, seleccionar **Aplicación web**.
3. **Nombre:** `AutoPeritajeIA Web Client`.
4. Presionar **Crear**.

---

## 📋 3. Credenciales Obtenidas del Proyecto

| Credencial | Identificador de Cliente (Client ID) | Uso en la Aplicación |
| :--- | :--- | :--- |
| **Web Client ID** *(Requerido)* | `899023832983-f6bbanhisj2d8tf08mhaecgmlc6bigjh.apps.googleusercontent.com` | Parámetro obligatorio para Android Credential Manager / GoogleIdOption en `LoginActivity.kt`. |
| **Android Client ID** | `899023832983-a74optimt4nnlqeldfvg1tdrff06i10b.apps.googleusercontent.com` | Vinculación del paquete Android `com.ehome.autoperitajeia` con los Google Play Services. |

---

## 🚀 4. Integración en el Código Android

En la aplicación Android Studio, el `Web Client ID` se utiliza para solicitar tokens firmados de identidad:

```kotlin
val googleIdOption = GetGoogleIdOption.Builder()
    .setFilterByAuthorizedAccounts(false)
    .setServerClientId("899023832983-f6bbanhisj2d8tf08mhaecgmlc6bigjh.apps.googleusercontent.com")
    .setAutoSelectEnabled(true)
    .build()
```
