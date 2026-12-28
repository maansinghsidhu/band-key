# Política de Privacidad — BandKey (`com.northfield.bandkey`)

**Fecha de vigencia:** 28 de diciembre de 2026  
**Editor:** Northfield Software LTD (Desarrollador: Maani Singh)  
**Dirección registrada:** 89 Queens Head Road, Birmingham, Reino Unido  
**Contacto:** `maanindersinghsidhu@gmail.com`

## 1. Funcionamiento sin conexión y sin cuentas obligatorias
Las pruebas de examen FCC, los esquemas vectoriales, el atlas de bandas, la calculadora de dipolos/ROE y las notificaciones de preguntas diarias de BandKey funcionan 100% de forma local en tu dispositivo utilizando Room y Android DataStore. No se requiere la creación de cuentas ni conexión a internet para estudiar.

## 2. Inicio de sesión opcional con Google y sincronización en Cloud Firestore
Si decides opcionalmente iniciar sesión con Google en Ajustes para sincronizar tus intentos de examen, subelementos débiles, notas del tutor IA y construcciones de antenas guardadas entre dispositivos:
- La autenticación se maneja a través de Google Credential Manager y Firebase Authentication (`fleet-04-maani`, inquilino `band-key-vwwzu`).
- Los registros sincronizados se almacenan estrictamente bajo tu documento de usuario privado (`/users/{uid}/...`) en Cloud Firestore (`band-key`).
- No vendemos, alquilamos ni compartimos tus datos personales con anunciantes o corredores de datos de terceros.

## 3. Tutor de conceptos RF Gemini AI opcional
Cuando tocas **Preguntar al tutor de RF Gemini**, solo el texto público seleccionado de la pregunta FCC, el código del subelemento y el título del esquema se envían a Firebase AI Logic (`gemini-2.5-flash`) para generar tu explicación de RF. No se incluye ninguna información de identidad personal en los mensajes de la IA.

## 4. Pagos y Google Play Billing
Las suscripciones y desbloqueos vitalicios se procesan directamente mediante Google Play Billing. Northfield Software LTD nunca recibe ni almacena los datos de tu tarjeta de crédito o información bancaria.

## 5. Permisos y eliminación de datos
BandKey solicita cero permisos confidenciales en tiempo de ejecución (sin cámara, ubicación, micrófono o contactos). Las notificaciones (`POST_NOTIFICATIONS`) son estrictamente opcionales para las acciones del cuestionario diario. Puedes cerrar sesión, exportar/eliminar registros locales de estudio o solicitar la eliminación de registros en la nube en cualquier momento enviando un correo a `maanindersinghsidhu@gmail.com`.
