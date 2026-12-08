import { Link } from 'react-router'

export default function NotFound({ message }: { message: string }) {
  return (
    <div>
      <h1>{message}</h1>
      <Link to="/">목록으로</Link>
    </div>
  )
}
