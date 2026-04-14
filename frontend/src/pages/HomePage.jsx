import { useEffect, useState } from 'react'
import HeroSection from '../components/HeroSection'
import PreviewGrid from '../components/PreviewGrid'
import StatusMessage from '../components/StatusMessage'
import { fetchProfiles } from '../services/portfolioService'

function HomePage() {
  const [profile, setProfile] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    async function loadProfile() {
      try {
        const profiles = await fetchProfiles()
        setProfile(profiles[0] ?? null)
      } catch {
        setError('The backend profile data could not be loaded, so fallback homepage content is being used.')
      }
    }

    loadProfile()
  }, [])

  return (
    <>
      {error ? (
        <StatusMessage title="Using fallback homepage content" description={error} />
      ) : null}
      <HeroSection profile={profile} />
      <PreviewGrid />
    </>
  )
}

export default HomePage
