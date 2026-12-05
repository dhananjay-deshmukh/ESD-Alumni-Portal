import { useFetch } from '../hooks/useFetch';
import ProfileHeader from './profile/ProfileHeader';
import ContactSection from './profile/ContactSection';
import EducationSection from './profile/EducationSection';
import OrganisationSection from './profile/OrganisationSection';

// Main alumni self-service page: profile header, contact editor, education, and work history.
export default function AlumniProfilePage() {
  const { status, data: profile, error, reload } = useFetch('/api/alumni/me');

  if (status === 'loading') {
    return <main><p className="loading">Loading your profile…</p></main>;
  }
  if (status === 'error') {
    return <main><p className="status error">{error.message}</p></main>;
  }

  return (
    <main>
      <ProfileHeader profile={profile} />
      <ContactSection contact={profile} onUpdate={reload} />
      <EducationSection />
      <OrganisationSection />
    </main>
  );
}
