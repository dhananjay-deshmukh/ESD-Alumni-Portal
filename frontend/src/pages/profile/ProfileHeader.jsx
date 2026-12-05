// Shows the alumni's identity: name, roll number, graduation year, and read-only login email.
export default function ProfileHeader({ profile }) {
  return (
    <section className="card">
      <div className="profile-name">
        <h2>{profile.firstName} {profile.lastName}</h2>
        <span className="profile-roll">{profile.rollNumber}</span>
      </div>
      <dl className="info-grid">
        <dt>Graduation Year</dt>
        <dd>{profile.graduationYear}</dd>
        <dt>Login Email</dt>
        <dd>
          {profile.email}
          <small className="muted"> — Google login, cannot be changed</small>
        </dd>
      </dl>
    </section>
  );
}
