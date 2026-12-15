import { createBrowserRouter } from 'react-router'
import App from './App'
import NotFoundPage from './pages/NotFoundPage'
import TemplateDetailPage from './pages/TemplateDetailPage'
import TemplateListPage from './pages/TemplateListPage'

export const router = createBrowserRouter([
  {
    Component: App,
    children: [
      { path: '/', Component: TemplateListPage },
      { path: '/templates/:id', Component: TemplateDetailPage },
      { path: '*', Component: NotFoundPage },
    ],
  },
])
