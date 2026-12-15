import { createBrowserRouter } from 'react-router'
import App from './App'
import NotFoundPage from './pages/NotFoundPage'
import PrivacyPage from './pages/PrivacyPage'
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
      { path: '/terms', Component: TermsPage },
      { path: '*', Component: NotFoundPage },
    ],
  },
])
