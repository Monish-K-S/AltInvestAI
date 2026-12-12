export type Risk = 'LOW' | 'MEDIUM' | 'HIGH'

export interface Opportunity {
  id: string
  name: string
  unitPrice: number
  unitsLeft: number
  expectedReturnMin: number
  expectedReturnMax: number
  returnRange: string
  risk: Risk
  lockInMonths: number
  exit: string
}

export interface ChatMessage {
  role: 'USER' | 'ASSISTANT'
  content: string
  toolsUsed?: string[]
}

export interface ChatResponse {
  sessionId: string
  response: string
  toolsUsed: string[]
}
