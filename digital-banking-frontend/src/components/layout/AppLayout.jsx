import { useState } from 'react'
import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import { Bell, ChevronDown, LayoutDashboard, Landmark, Users, ShieldCheck, ArrowLeftRight, History, UserRound, LogOut, Menu, X, Search, LockKeyhole } from 'lucide-react'
import { useAuth } from '../../context/AuthContext'

export default function AppLayout() {
  const [open, setOpen] = useState(false)
  const { user, logout, hasRole } = useAuth()
  const navigate = useNavigate()
  const leave = async () => { await logout(); navigate('/login') }
  const items = [
    ['/dashboard', LayoutDashboard, 'Dashboard'],
    ['/accounts', Landmark, 'My Accounts'],
    ['/beneficiaries', Users, 'Beneficiaries'],
    ['/transfer', ArrowLeftRight, 'Transfers'],
    ['/transactions', History, 'Transactions'],
    ['/kyc', ShieldCheck, 'KYC'],
    ['/notifications', Bell, 'Notifications'],
    ['/profile', UserRound, 'My Profile'],
    ['/security', LockKeyhole, 'Security'],
  ]
  if (hasRole('KYC_REVIEWER', 'ROLE_KYC_REVIEWER', 'ADMIN', 'ROLE_ADMIN')) items.splice(5, 1, ['/kyc/review', ShieldCheck, 'KYC Review'])
  return <div className="app-shell">
    <header className="topbar"><button className="icon-button mobile-menu" onClick={() => setOpen(true)}><Menu /></button><div className="brand">NOVA <span>BANK</span></div><div className="top-search"><Search size={17}/><input aria-label="Search" placeholder="Search banking services" /></div><button className="icon-button" onClick={() => navigate('/notifications')}><Bell size={20}/></button><button className="profile-button"><UserRound size={18}/><span>{user?.email?.split('@')[0] || 'Customer'}</span><ChevronDown size={16}/></button></header>
    {open && <button className="drawer-backdrop" aria-label="Close menu" onClick={() => setOpen(false)} />}
    <aside className={`sidebar ${open ? 'open' : ''}`}><button className="icon-button drawer-close" onClick={() => setOpen(false)}><X /></button><nav>{items.map(([to, Icon, label]) => <NavLink key={to} to={to} onClick={() => setOpen(false)}><Icon size={18}/><span>{label}</span></NavLink>)}</nav><button className="logout" onClick={leave}><LogOut size={18}/> Logout</button></aside>
    <main className="main-content"><Outlet /></main>
  </div>
}
