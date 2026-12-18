import type { AxiosResponse } from 'axios'
import { describe, expect, it } from 'vitest'
import { unwrap, unwrapVoid } from './api'

function response(data: unknown): Promise<AxiosResponse<unknown>> {
  return Promise.resolve({ data } as AxiosResponse<unknown>)
}

describe('unwrap', () => {
  it('returns data from a successful API response', async () => {
    await expect(unwrap<{ id: number }>(response({
      success: true,
      message: 'OK',
      data: { id: 7 },
    }))).resolves.toEqual({ id: 7 })
  })

  it('rejects unsuccessful API responses with the server message', async () => {
    await expect(unwrap(response({
      success: false,
      message: 'No autorizado',
      data: null,
    }))).rejects.toThrow('No autorizado')
  })

  it('rejects responses that do not match the API envelope', async () => {
    await expect(unwrap(response({ data: [] })))
      .rejects.toThrow('La respuesta del servidor no tiene el formato esperado.')
  })

  it('accepts successful void responses without a data field', async () => {
    await expect(unwrapVoid(response({
      success: true,
      message: 'Deleted',
    }))).resolves.toBeUndefined()
  })

  it('rejects unsuccessful void responses with the server message', async () => {
    await expect(unwrapVoid(response({
      success: false,
      message: 'No se pudo eliminar',
    }))).rejects.toThrow('No se pudo eliminar')
  })
})
