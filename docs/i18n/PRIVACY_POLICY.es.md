# Política de Privacidad — InkMatrix

**Fecha de vigencia:** 27 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD, 89 Queens Head Road, Birmingham, Reino Unido  
**Contacto:** maanindersinghsidhu@gmail.com  
**Política en línea:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ink-matrix

## 1. Funcionamiento Offline y Cero Rastreo
InkMatrix funciona 100% offline por defecto para cotizaciones de tallas, costos de pantallas/bordado y exportaciones de tickets. Mostramos **cero anuncios** y no incluimos **ningún SDK de publicidad de terceros ni rastreadores de comportamiento**.

## 2. Datos Almacenados Localmente
Los presupuestos, costos de prendas base, estaciones Pantone y preferencias de tarifas por hora se almacenan localmente en su dispositivo mediante Android Room y DataStore Preferences.

## 3. Sincronización en la Nube e Inicio de Sesión con Google (Opcional)
Si decide iniciar sesión con Google en los ajustes, InkMatrix utiliza Google Credential Manager y un inquilino aislado de Firebase Authentication (`ink-matrix-bkdes`) junto con una base de datos Cloud Firestore dedicada (`ink-matrix`) exclusivamente para respaldar y sincronizar sus propios presupuestos bajo `/users/{uid}/`.

## 4. IA de Especificaciones de Diseño (Gemini 2.5 Flash)
Cuando selecciona explícitamente una imagen de maqueta para estimación por IA, la imagen se procesa mediante Firebase AI Logic (`gemini-2.5-flash`) únicamente para devolver separaciones de color y estimaciones de puntadas. Al estar offline, InkMatrix realiza un análisis heurístico local en el dispositivo sin transmisión por red.

## 5. Compras y Eliminación de Datos
Las suscripciones y compras vitalicias se procesan mediante Google Play Billing. Para eliminar datos locales, desinstale la aplicación o borre los presupuestos guardados en la pestaña Catálogo. Para solicitar la eliminación de datos en la nube, contacte a `maanindersinghsidhu@gmail.com`.