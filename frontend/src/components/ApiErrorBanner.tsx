import { ApiError } from '../api/client'

export function ApiErrorBanner({ error }: { error: unknown }) {
  if (!error) {
    return null
  }
  const message = error instanceof ApiError ? `${error.code}: ${error.message}` : 'Something went wrong'
  return (
    <div className="banner" role="alert">
      {message}
    </div>
  )
}
