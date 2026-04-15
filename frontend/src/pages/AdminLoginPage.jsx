import { useEffect, useMemo, useState } from 'react'
import { Link, useLocation } from 'react-router-dom'
import PageHeader from '../components/PageHeader'
import { pageContent } from '../assets/portfolioData'
import StatusMessage from '../components/StatusMessage'
import {
  fetchAdminSession,
  getAdminLogoutUrl,
  getGoogleAdminLoginUrl,
} from '../services/portfolioService'

function AdminLoginPage() {
  const location = useLocation()
  const [session, setSession] = useState(null)
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    async function loadSession() {
      setIsLoading(true)
      setError('')

      try {
        const sessionResponse = await fetchAdminSession()
        setSession(sessionResponse)
      } catch {
        setError('Could not check the current admin session. Make sure the backend is running.')
      } finally {
        setIsLoading(false)
      }
    }

    loadSession()
  }, [])

  const feedbackMessage = useMemo(() => {
    const searchParams = new URLSearchParams(location.search)

    if (searchParams.get('login') === 'success') {
      return {
        tone: 'success',
        title: 'Login successful',
        description: 'Your Google account is now signed in for admin access.',
      }
    }

    if (searchParams.get('logout') === 'success') {
      return {
        tone: 'success',
        title: 'Logged out',
        description: 'Your admin session was closed successfully.',
      }
    }

    if (searchParams.get('error') === 'unauthorized') {
      return {
        tone: 'error',
        title: 'Access denied',
        description:
          'That Google account is not the authorized portfolio admin account. Sign in with your approved admin email instead.',
      }
    }

    if (searchParams.get('error') === 'oauth_failed') {
      return {
        tone: 'error',
        title: 'Google sign-in failed',
        description:
          'The OAuth flow did not complete successfully. Check your Google OAuth client settings and try again.',
      }
    }

    return null
  }, [location.search])

  const googleLoginUrl = getGoogleAdminLoginUrl()
  const adminLogoutUrl = getAdminLogoutUrl()
  const isGoogleLoginReady = Boolean(session?.oauthConfigured)

  return (
    <div className="space-y-8">
      <PageHeader
        eyebrow={pageContent.adminLogin.eyebrow}
        title={pageContent.adminLogin.title}
        description={pageContent.adminLogin.description}
      />

      {feedbackMessage ? (
        <StatusMessage
          title={feedbackMessage.title}
          description={feedbackMessage.description}
          tone={feedbackMessage.tone}
        />
      ) : null}

      {error ? <StatusMessage title="Session unavailable" description={error} tone="error" /> : null}

      {!isLoading && session && !session.oauthConfigured ? (
        <StatusMessage
          title="Google OAuth is not configured yet"
          description="The backend is running, but GOOGLE_CLIENT_ID and GOOGLE_CLIENT_SECRET are not set yet. Add those environment variables, restart the backend, then try Google sign-in again."
          tone="warning"
        />
      ) : null}

      <section className="max-w-xl rounded-[2rem] border border-slate-200 bg-white p-8 shadow-soft">
        <p className="text-sm leading-7 text-slate-600">
          Sign in with the Google account configured as your portfolio admin email. After Google
          login succeeds, Spring Security will send you back to the admin dashboard.
        </p>

        <div className="mt-6 space-y-4 rounded-[1.5rem] bg-slate-50 p-5">
          <p className="text-xs font-semibold uppercase tracking-[0.2em] text-slate-400">
            Current session
          </p>
          {isLoading ? (
            <p className="text-sm text-slate-600">Checking your admin login status...</p>
          ) : session?.authenticated ? (
            <div className="space-y-2 text-sm text-slate-700">
              <p>
                Signed in as <span className="font-semibold">{session.name || 'Admin user'}</span>
              </p>
              <p>{session.email || 'Email unavailable'}</p>
              <p className={session.admin ? 'text-emerald-700' : 'text-red-600'}>
                {session.admin
                  ? 'This account is authorized for admin access.'
                  : 'This account is signed in, but not authorized for admin access.'}
              </p>
              {session.devMode ? (
                <p className="text-slate-500">
                  Dev mode is currently open, so admin actions are also available locally without
                  Google sign-in.
                </p>
              ) : null}
            </div>
          ) : (
            <p className="text-sm text-slate-600">No active admin session yet.</p>
          )}
        </div>

        <div className="mt-6 flex flex-wrap gap-3">
          {isGoogleLoginReady ? (
            <a
              href={googleLoginUrl}
              className="rounded-full bg-brand-accent px-6 py-3 text-sm font-semibold text-white transition hover:bg-blue-700"
            >
              Continue with Google
            </a>
          ) : (
            <button
              type="button"
              disabled
              className="cursor-not-allowed rounded-full bg-slate-300 px-6 py-3 text-sm font-semibold text-white"
            >
              Continue with Google
            </button>
          )}
          <Link
            to="/admin-dashboard"
            className="rounded-full border border-slate-300 px-6 py-3 text-sm font-semibold text-slate-700 transition hover:border-brand-accent hover:text-brand-accent"
          >
            Open Dashboard
          </Link>
          {session?.authenticated ? (
            <a
              href={adminLogoutUrl}
              className="rounded-full border border-red-200 px-6 py-3 text-sm font-semibold text-red-600 transition hover:border-red-300 hover:bg-red-50"
            >
              Sign Out
            </a>
          ) : null}
        </div>

        <div className="mt-6 rounded-[1.5rem] border border-slate-200 p-5">
          <h2 className="text-base font-semibold text-brand-navy">Google OAuth setup checklist</h2>
          <ul className="mt-3 space-y-2 text-sm leading-6 text-slate-600">
            <li>Set `GOOGLE_CLIENT_ID` and `GOOGLE_CLIENT_SECRET` in the backend environment.</li>
            <li>Set `ADMIN_EMAIL` to the Google account allowed to manage the portfolio.</li>
            <li>Restart the backend after setting those environment variables.</li>
            <li>
              In Google Cloud, add the backend redirect URI:
              `http://localhost:8080/login/oauth2/code/google`
            </li>
          </ul>
        </div>
      </section>
    </div>
  )
}

export default AdminLoginPage
