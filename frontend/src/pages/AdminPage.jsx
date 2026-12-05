import { useState } from 'react';
import AlumniTab from './admin/AlumniTab';
import OrganisationsTab from './admin/OrganisationsTab';

// Admin dashboard with two tabs: alumni search and organisation management.
export default function AdminPage() {
  const [activeTab, setActiveTab] = useState('alumni');

  return (
    <main>
      <h1>Admin Dashboard</h1>
      <div className="tabs">
        <button
          className={`tab${activeTab === 'alumni' ? ' tab--active' : ''}`}
          onClick={() => setActiveTab('alumni')}>
          Alumni
        </button>
        <button
          className={`tab${activeTab === 'orgs' ? ' tab--active' : ''}`}
          onClick={() => setActiveTab('orgs')}>
          Organisations
        </button>
      </div>
      {activeTab === 'alumni'
        ? <AlumniTab />
        : <OrganisationsTab />}
    </main>
  );
}
