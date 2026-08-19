import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import { AuthProvider } from './auth/AuthContext'
import { CityProvider } from './city/CityContext'
import { VisitListProvider } from './city/VisitListContext'
import { RequireAuth } from './auth/RequireAuth'
import { Shell } from './layout/Shell'
import { ExplorePage } from './pages/ExplorePage'
import { LoginPage } from './pages/LoginPage'
import { PlanPage } from './pages/PlanPage'
import { RegisterPage } from './pages/RegisterPage'
import { NotificationsPage } from './pages/NotificationsPage'
import { SavedDetailPage } from './pages/SavedDetailPage'
import { SavedPage } from './pages/SavedPage'

const queryClient = new QueryClient({
  defaultOptions: {
    queries: { retry: false, refetchOnWindowFocus: false },
  },
})

export default function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <AuthProvider>
        <CityProvider>
          <VisitListProvider>
          <BrowserRouter>
            <Routes>
              <Route element={<Shell />}>
                <Route path="/" element={<ExplorePage />} />
                <Route path="/plan" element={<PlanPage />} />
                <Route path="/login" element={<LoginPage />} />
                <Route path="/register" element={<RegisterPage />} />
                <Route
                  path="/saved"
                  element={
                    <RequireAuth>
                      <SavedPage />
                    </RequireAuth>
                  }
                />
                <Route
                  path="/saved/:id"
                  element={
                    <RequireAuth>
                      <SavedDetailPage />
                    </RequireAuth>
                  }
                />
                <Route
                  path="/alerts"
                  element={
                    <RequireAuth>
                      <NotificationsPage />
                    </RequireAuth>
                  }
                />
                <Route path="*" element={<Navigate to="/" replace />} />
              </Route>
            </Routes>
          </BrowserRouter>
          </VisitListProvider>
        </CityProvider>
      </AuthProvider>
    </QueryClientProvider>
  )
}
