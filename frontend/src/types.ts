export type Role = 'ADMIN' | 'INVENTORY_USER'
export type RecordStatus = 'ACTIVE' | 'INACTIVE'
export type MovementType = 'IN' | 'OUT'

export interface User {
  id: string
  name: string
  username: string
  email: string
  role: Role
  status: RecordStatus
  createdAt: string
}

export interface Category {
  id: string
  name: string
  description: string
  status: RecordStatus
}

export interface Product {
  id: string
  sku: string
  name: string
  description: string
  categoryId: string
  purchasePrice: number
  salePrice: number
  stock: number
  minimumStock: number
  status: RecordStatus
  createdAt: string
}

export interface MovementLine {
  productId: string
  productName: string
  quantity: number
  stockBefore: number
  stockAfter: number
}

export interface Movement {
  id: string
  code: string
  type: MovementType
  date: string
  userName: string
  reason: string
  lines: MovementLine[]
}

export interface ProductInput extends Omit<Product, 'id' | 'stock' | 'status' | 'createdAt'> {
  initialStock: number
}

export interface ProductImportRow {
  rowNumber: number
  sku: string | null
  name: string | null
  categoryName: string | null
  purchasePrice: number | null
  salePrice: number | null
  stockQuantity: number | null
  minimumStock: number | null
  description: string | null
  categoryId: string | null
  valid: boolean
  errors: string[]
}

export interface ProductImportPreview {
  importId: string
  totalRows: number
  validCount: number
  errorCount: number
  duplicateCount: number
  missingCategoryCount: number
  expiresAt: string
  rows: ProductImportRow[]
}

export interface ProductImportResult {
  importedCount: number
  skippedCount: number
  errorCount: number
  errors: ProductImportRow[]
}
