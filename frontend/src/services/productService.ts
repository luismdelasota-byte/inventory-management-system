import { api, unwrap } from './api'
import type { Product, ProductInput } from '../types'
import type { ProductImportPreview, ProductImportResult } from '../types'

export async function getProducts(): Promise<Product[]> {
  return unwrap<Product[]>(api.get<unknown>('/products'))
}

export async function createProduct(product: ProductInput): Promise<Product> {
  const { initialStock, ...fields } = product
  return unwrap<Product>(api.post<unknown>('/products', { ...fields, categoryId: Number(fields.categoryId), initialStock }))
}

export async function updateProduct(id: string, product: Omit<ProductInput, 'initialStock'>): Promise<Product> {
  const { sku, name, description, categoryId, purchasePrice, salePrice, minimumStock } = product
  return unwrap<Product>(api.put<unknown>(`/products/${id}`, {
    sku,
    name,
    description,
    categoryId: Number(categoryId),
    purchasePrice,
    salePrice,
    minimumStock,
  }))
}

export async function toggleProductStatus(id: string): Promise<Product> {
  return unwrap<Product>(api.patch<unknown>(`/products/${id}/status`))
}

export async function downloadProductTemplate(): Promise<void> {
  const response = await api.get<Blob>('/products/import/template', { responseType: 'blob' })
  const url = URL.createObjectURL(response.data)
  const link = document.createElement('a')
  link.href = url
  link.download = 'plantilla_importacion_productos.xlsx'
  document.body.appendChild(link)
  link.click()
  link.remove()
  URL.revokeObjectURL(url)
}

export async function previewProductImport(file: File): Promise<ProductImportPreview> {
  const form = new FormData()
  form.append('file', file)
  return unwrap<ProductImportPreview>(api.post<unknown>('/products/import/preview', form, {
    headers: { 'Content-Type': 'multipart/form-data' },
  }))
}

export async function confirmProductImport(importId: string): Promise<ProductImportResult> {
  return unwrap<ProductImportResult>(api.post<unknown>('/products/import/confirm', { importId }))
}
