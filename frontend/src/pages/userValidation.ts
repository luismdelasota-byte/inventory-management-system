import { z } from 'zod'

const fullNamePattern = /^[\p{L} ]+$/u
const usernamePattern = /^[\p{L}]+$/u
const emailPattern = /^[A-Za-z0-9._-]+@[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?(?:\.[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?)+$/
const passwordPattern = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[^A-Za-z0-9]).+$/

export const userSchema = z.object({
  name: z.string()
    .trim()
    .min(1, 'El nombre completo es obligatorio.')
    .max(150, 'El nombre completo no puede superar 150 caracteres.')
    .regex(fullNamePattern, 'El nombre completo solo puede contener letras y espacios.')
    .refine((value) => value === value.toUpperCase(), 'El nombre completo debe estar en mayúsculas.'),
  username: z.string()
    .trim()
    .min(1, 'El nombre de usuario es obligatorio.')
    .max(100, 'El nombre de usuario no puede superar 100 caracteres.')
    .regex(usernamePattern, 'El nombre de usuario solo puede contener letras, sin espacios.')
    .refine((value) => value === value.toUpperCase(), 'El nombre de usuario debe estar en mayúsculas.'),
  email: z.string()
    .trim()
    .min(1, 'El correo electrónico es obligatorio.')
    .max(255, 'El correo electrónico no puede superar 255 caracteres.')
    .regex(emailPattern, 'Introduce un correo electrónico válido sin espacios, tildes ni símbolos especiales.'),
  role: z.enum(['ADMIN', 'INVENTORY_USER']),
  password: z.string()
    .max(100, 'La contraseña no puede superar 100 caracteres.')
    .optional()
    .refine((value) => !value || value.length >= 6, 'La contraseña debe tener al menos 6 caracteres.')
    .refine((value) => !value || passwordPattern.test(value), 'La contraseña debe incluir mayúscula, minúscula, número y símbolo.'),
})

export type UserValues = z.infer<typeof userSchema>
