import { createBrowserRouter } from 'react-router'
import App from './App'
import NotFoundPage from './pages/NotFoundPage'
import PrivacyPage from './pages/PrivacyPage'
import PrivacyPrevious20261225Page from './pages/PrivacyPrevious20261225Page'
import PrivacyPreviousPage from './pages/PrivacyPreviousPage'
import TemplateDetailPage from './pages/TemplateDetailPage'
import TemplateListPage from './pages/TemplateListPage'
import TermsPage from './pages/TermsPage'

export const router = createBrowserRouter([
  {
    Component: App,
    children: [
      { path: '/', Component: TemplateListPage },
      { path: '/templates/:id', Component: TemplateDetailPage },
      { path: '/privacy', Component: PrivacyPage },
      { path: '/privacy/2026-12-16', Component: PrivacyPreviousPage },
      { path: '/privacy/2026-12-25', Component: PrivacyPrevious20261225Page },
      { path: '/terms', Component: TermsPage },
      { path: '*', Component: NotFoundPage },
    ],
  },
])
