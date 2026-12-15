import { describe, expect, it } from 'vitest'
import { userSchema } from './userValidation'

const validUser = {
  name: 'JUAN PEREZ',
  username: 'JUANPEREZ',
  email: 'juan.perez-1_test@example.com',
  role: 'INVENTORY_USER' as const,
  password: 'Password1!',
}

describe('userSchema', () => {
  it('accepts valid user values', () => {
    expect(userSchema.safeParse(validUser).success).toBe(true)
  })

  it.each([
    ['name', { ...validUser, name: 'Juan Perez' }, 'mayúsculas'],
    ['name', { ...validUser, name: 'JUAN123' }, 'solo puede contener letras'],
    ['username', { ...validUser, username: 'JUAN PEREZ' }, 'sin espacios'],
    ['username', { ...validUser, username: 'JuanPerez' }, 'mayúsculas'],
    ['email', { ...validUser, email: 'juan perez@example.com' }, 'válido'],
    ['email', { ...validUser, email: 'juanñ@example.com' }, 'válido'],
    ['password', { ...validUser, password: 'password1!' }, 'mayúscula'],
    ['password', { ...validUser, password: 'PASSWORD1' }, 'símbolo'],
  ])('rejects invalid %s values', (_field, values, message) => {
    const result = userSchema.safeParse(values)

    expect(result.success).toBe(false)
    if (!result.success) {
      expect(result.error.issues.some((issue) => issue.message.includes(message))).toBe(true)
    }
  })
})
