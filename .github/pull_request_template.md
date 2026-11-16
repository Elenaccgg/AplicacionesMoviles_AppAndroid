## 📝 Descripción

<!-- ¿Qué hace este PR? Explícalo en 2-3 frases. -->


## 🔗 Issue relacionado

Closes #

## 🏷️ Tipo de cambio

- [ ] ✨ Nueva funcionalidad (`feature`)
- [ ] 🐛 Corrección de error (`fix`)
- [ ] ♻️ Refactorización (`refactor`)
- [ ] 📚 Documentación (`docs`)
- [ ] 🔧 Configuración / dependencias (`chore`)
- [ ] 🧪 Pruebas (`test`)
- [ ] ♿ Accesibilidad y consistencia visual (`accessibility`)

## 🧭 Área afectada

- [ ] Cuenta (login, registro, perfil, ajustes)
- [ ] Adopciones (catálogo, detalle, mapa de protectoras)
- [ ] Solicitudes de adopción
- [ ] Visitas
- [ ] Tienda
- [ ] Notificaciones
- [ ] Base del proyecto (navegación, tema, Hilt, Gradle)

## 🧪 Cómo probarlo

<!-- Pasos para que la revisora compruebe que funciona. -->

1.
2.
3.

## 📸 Capturas

<!-- Obligatorio si el cambio afecta a la interfaz. Borra esta sección si no aplica. -->

| Antes | Después |
|---|---|
|  |  |

## ✅ Checklist

**General**
- [ ] El proyecto compila sin errores.
- [ ] He probado los cambios en el emulador o en un móvil real.
- [ ] He formateado el código (`Ctrl + Alt + L` / `Cmd + Option + L`).
- [ ] Los commits siguen el formato acordado (`feat:`, `fix:`...).
- [ ] No subo claves, contraseñas ni archivos de configuración local.
- [ ] He actualizado el README si el cambio lo requiere.

**Interfaz**
- [ ] Todos los textos nuevos están en `strings.xml`.
- [ ] Uso colores y tipografía del tema de Material 3.
- [ ] Se ve bien en tema claro y oscuro.
- [ ] Se ve bien en móvil, en horizontal y en tablet.

**Arquitectura y datos**
- [ ] Respeto el flujo UI → ViewModel → Repository → Fuente de datos.
- [ ] El ViewModel expone su estado (EstadoX) con StateFlow.
- [ ] Las dependencias se inyectan con Hilt.
- [ ] Las entidades de Room nuevas llevan idUsuario (si son datos del usuario).

**Permisos** (si aplica)
- [ ] El permiso se pide en el momento de uso.
- [ ] La app funciona correctamente si el usuario lo deniega.

## 💬 Notas para la revisora

<!-- Dudas, decisiones que has tomado o partes en las que quieres que se fije especialmente. -->
