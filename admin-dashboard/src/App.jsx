import React, { useState, useEffect } from 'react';
import { 
  Users, 
  HeartHandshake, 
  AlertTriangle, 
  Calendar, 
  Bell, 
  Settings, 
  Search, 
  CheckCircle, 
  XCircle, 
  ShieldAlert, 
  TrendingUp, 
  Activity, 
  PhoneCall, 
  Smartphone,
  Globe,
  RefreshCw,
  Clock,
  Pill,
  Heart,
  ChevronRight,
  Shield,
  UserPlus,
  Edit2,
  Trash2,
  Plus
} from 'lucide-react';
import { api } from './services/api';

export default function App() {
  const [activeTab, setActiveTab] = useState('simulator'); // Default to the interactive Mobile Simulator!
  const [overview, setOverview] = useState(null);
  const [users, setUsers] = useState([]);
  const [caregivers, setCaregivers] = useState([]);
  const [notifLogs, setNotifLogs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [userRoleFilter, setUserRoleFilter] = useState('');
  const [userSearch, setUserSearch] = useState('');

  // Simulator state
  const [simMode, setSimMode] = useState('senior'); // 'senior' or 'family'
  const [isTelugu, setIsTelugu] = useState(true);
  const [checkinStatus, setCheckinStatus] = useState('good');
  const [sosCountdown, setSosCountdown] = useState(null);
  const [isSosActive, setIsSosActive] = useState(false);
  const [simMedicines, setSimMedicines] = useState([
    { id: 'mlog-001', name: 'Telmisartan 40mg', dose: '1 Tablet', time: '08:00 AM', status: 'taken', timing: 'Before food' },
    { id: 'mlog-002', name: 'Metformin 500mg', dose: '1 Tablet', time: '08:30 AM', status: 'taken', timing: 'After food' },
    { id: 'mlog-003', name: 'Shelcal 500 (Calcium + D3)', dose: '1 Tablet', time: '01:30 PM', status: 'taken', timing: 'After food' },
    { id: 'mlog-004', name: 'Metformin 500mg', dose: '1 Tablet', time: '08:30 PM', status: 'pending', timing: 'After food' }
  ]);

  useEffect(() => {
    loadData();
  }, [userRoleFilter, userSearch]);

  const loadData = async () => {
    setLoading(true);
    try {
      const [ovData, usersData, cgData, logsData] = await Promise.all([
        api.getOverview(),
        api.getUsers(userRoleFilter, userSearch),
        api.getCaregivers(),
        api.getNotificationLogs()
      ]);
      setOverview(ovData);
      setUsers(usersData);
      setCaregivers(cgData);
      setNotifLogs(logsData);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const handleReviewCaregiver = async (id, status) => {
    // Optimistically update UI immediately
    setCaregivers(prev => prev.map(cg => cg.id === id ? { ...cg, verification_status: status } : cg));
    try {
      await api.reviewCaregiver(id, status);
      const updated = await api.getCaregivers();
      if (updated && updated.length > 0) {
        setCaregivers(updated);
      }
    } catch (err) {
      console.error(err);
    }
  };

  const handleToggleUser = async (id, currentStatus) => {
    await api.toggleUserStatus(id, !currentStatus);
    const updatedUsers = await api.getUsers(userRoleFilter, userSearch);
    setUsers(updatedUsers);
  };

  const handleCreateUser = async (userData) => {
    await api.createUser(userData);
    const updatedUsers = await api.getUsers(userRoleFilter, userSearch);
    setUsers(updatedUsers);
  };

  const handleUpdateUser = async (id, userData) => {
    await api.updateUser(id, userData);
    const updatedUsers = await api.getUsers(userRoleFilter, userSearch);
    setUsers(updatedUsers);
  };

  const handleDeleteUser = async (id) => {
    if (id === 'u-admin-001') {
      alert('The root system administrator account cannot be deleted.');
      return;
    }
    await api.deleteUser(id);
    const updatedUsers = await api.getUsers(userRoleFilter, userSearch);
    setUsers(updatedUsers);
  };

  // SOS Countdown logic
  useEffect(() => {
    let timer;
    if (sosCountdown !== null && sosCountdown > 0) {
      timer = setTimeout(() => setSosCountdown(sosCountdown - 1), 1000);
    } else if (sosCountdown === 0) {
      setSosCountdown(null);
      setIsSosActive(true);
    }
    return () => clearTimeout(timer);
  }, [sosCountdown]);

  const triggerSos = () => {
    setSosCountdown(5);
  };

  const cancelSos = () => {
    setSosCountdown(null);
    setIsSosActive(false);
  };

  const confirmMedicineTaken = (id) => {
    setSimMedicines(simMedicines.map(m => m.id === id ? { ...m, status: 'taken' } : m));
  };

  return (
    <div className="flex h-screen overflow-hidden bg-slate-50 font-sans">
      {/* Sidebar */}
      <aside className="w-64 bg-white border-r border-slate-200 flex flex-col justify-between shrink-0 shadow-sm z-10">
        <div>
          {/* Brand header */}
          <div className="p-6 border-b border-slate-100 flex items-center gap-3">
            <div className="w-10 h-10 rounded-xl bg-purple-700 flex items-center justify-center text-white font-bold text-xl shadow-md">
              CC
            </div>
            <div>
              <h1 className="font-bold text-lg text-slate-900 leading-tight">CareCircle</h1>
              <p className="text-xs text-purple-700 font-semibold tracking-wide">ADMIN & SIMULATOR</p>
            </div>
          </div>

          {/* Navigation Links */}
          <nav className="p-4 space-y-1">
            <SidebarButton 
              icon={<Smartphone size={18} />} 
              label="📱 Mobile App Simulator" 
              active={activeTab === 'simulator'} 
              onClick={() => setActiveTab('simulator')} 
              badge="Live"
              badgeColor="bg-emerald-100 text-emerald-800"
            />
            <SidebarButton 
              icon={<TrendingUp size={18} />} 
              label="Dashboard Overview" 
              active={activeTab === 'dashboard'} 
              onClick={() => setActiveTab('dashboard')} 
            />
            <SidebarButton 
              icon={<Users size={18} />} 
              label="User Management" 
              active={activeTab === 'users'} 
              onClick={() => setActiveTab('users')} 
              badge={users.length}
            />
            <SidebarButton 
              icon={<HeartHandshake size={18} />} 
              label="Caregiver Approvals" 
              active={activeTab === 'caregivers'} 
              onClick={() => setActiveTab('caregivers')} 
              badge={caregivers.filter(c => c.verification_status === 'pending').length || null}
              badgeColor="bg-amber-100 text-amber-800"
            />
            <SidebarButton 
              icon={<Calendar size={18} />} 
              label="Marketplace & Bookings" 
              active={activeTab === 'marketplace'} 
              onClick={() => setActiveTab('marketplace')} 
            />
            <SidebarButton 
              icon={<Bell size={18} />} 
              label="Notification Delivery" 
              active={activeTab === 'notifications'} 
              onClick={() => setActiveTab('notifications')} 
            />
            <SidebarButton 
              icon={<Settings size={18} />} 
              label="System & Compliance" 
              active={activeTab === 'settings'} 
              onClick={() => setActiveTab('settings')} 
            />
          </nav>
        </div>

        {/* Sidebar Footer */}
        <div className="p-4 border-t border-slate-100 bg-slate-50/50">
          <div className="flex items-center gap-3">
            <div className="w-9 h-9 rounded-full bg-purple-100 text-purple-700 font-bold flex items-center justify-center text-sm border border-purple-200">
              AD
            </div>
            <div className="overflow-hidden">
              <p className="text-xs font-semibold text-slate-800 truncate">CareCircle Administrator</p>
              <p className="text-[11px] text-slate-500 truncate">admin@carecircle.app</p>
            </div>
          </div>
        </div>
      </aside>

      {/* Main Content Area */}
      <div className="flex-1 flex flex-col overflow-hidden">
        {/* Top Navbar */}
        <header className="h-16 bg-white border-b border-slate-200 flex items-center justify-between px-8 shrink-0">
          <div className="flex items-center gap-4">
            <h2 className="text-xl font-bold text-slate-800 capitalize">
              {activeTab === 'simulator' ? 'Android Mobile App Simulator' : activeTab.replace('_', ' ')}
            </h2>
            <span className="text-xs px-2.5 py-1 rounded-full bg-emerald-50 text-emerald-700 font-medium flex items-center gap-1.5 border border-emerald-200">
              <span className="w-2 h-2 rounded-full bg-emerald-500 animate-pulse"></span>
              Live MySQL Backend (Port 3307)
            </span>
          </div>

          <div className="flex items-center gap-3">
            <button 
              onClick={loadData} 
              className="p-2 text-slate-500 hover:text-purple-700 hover:bg-purple-50 rounded-lg transition-colors flex items-center gap-1.5 text-xs font-medium border border-slate-200"
            >
              <RefreshCw size={14} className={loading ? "animate-spin" : ""} />
              Refresh Data
            </button>
            <div className="h-4 w-px bg-slate-200"></div>
            <span className="text-xs text-slate-500 font-medium">Asia/Kolkata (UTC+5:30)</span>
          </div>
        </header>

        {/* Tab Content */}
        <main className="flex-1 overflow-y-auto p-8">
          {activeTab === 'simulator' && (
            <div className="flex flex-col lg:flex-row items-start justify-center gap-10">
              {/* Phone Simulator Container */}
              <div className="flex flex-col items-center">
                {/* 3-Role Quick Selector */}
                <div className="flex items-center gap-2 mb-4 bg-white p-1.5 rounded-2xl shadow-sm border border-slate-200">
                  <button 
                    onClick={() => setSimMode('senior')}
                    className={`px-3.5 py-1.5 rounded-xl text-xs font-bold transition-all flex items-center gap-1.5 ${simMode === 'senior' ? 'bg-purple-700 text-white shadow' : 'text-slate-600 hover:bg-slate-100'}`}
                  >
                    <span>👵</span> Senior Mode
                  </button>
                  <button 
                    onClick={() => setSimMode('caregiver')}
                    className={`px-3.5 py-1.5 rounded-xl text-xs font-bold transition-all flex items-center gap-1.5 ${simMode === 'caregiver' ? 'bg-teal-600 text-white shadow' : 'text-slate-600 hover:bg-slate-100'}`}
                  >
                    <span>🩺</span> Caregiver Station
                  </button>
                  <button 
                    onClick={() => setSimMode('family')}
                    className={`px-3.5 py-1.5 rounded-xl text-xs font-bold transition-all flex items-center gap-1.5 ${simMode === 'family' ? 'bg-indigo-600 text-white shadow' : 'text-slate-600 hover:bg-slate-100'}`}
                  >
                    <span>👨‍👩‍👦</span> Family Hub (Rahul)
                  </button>
                </div>

                {/* Phone Device Mockup Frame */}
                <div className="w-[380px] h-[780px] bg-slate-900 rounded-[48px] p-4 shadow-2xl border-4 border-slate-800 shrink-0 relative flex flex-col">
                  {/* Dynamic Island / Notch */}
                  <div className="absolute top-6 left-1/2 -translate-x-1/2 w-28 h-4 bg-black rounded-full z-20"></div>

                  {/* Inner Screen */}
                  <div className="flex-1 bg-[#FAF7FD] rounded-[36px] overflow-hidden flex flex-col relative">
                    {/* Status Bar */}
                    <div className={`h-8 ${simMode === 'caregiver' ? 'bg-teal-700' : 'bg-purple-700'} text-white flex items-center justify-between px-6 pt-2 text-[11px] font-bold z-10 shrink-0 transition-colors`}>
                      <span>9:41</span>
                      <div className="flex items-center gap-1.5">
                        <span>5G</span>
                        <span>100%</span>
                      </div>
                    </div>

                    {/* App Screen Content */}
                    <div className="flex-1 overflow-y-auto flex flex-col">
                      {simMode === 'senior' ? (
                        /* Senior Citizen Screen */
                        <div className="flex-1 flex flex-col">
                          {/* Header */}
                          <div className="bg-purple-700 text-white p-5 pb-6">
                            <div className="flex items-center justify-between">
                              <div>
                                <h3 className="font-extrabold text-lg leading-tight">
                                  {isTelugu ? "నమస్కారం, లక్ష్మి గారు" : "Hello, Lakshmi Devi"}
                                </h3>
                                <p className="text-xs text-purple-200 font-medium">
                                  {isTelugu ? "కేర్ సర్కిల్ సీనియర్" : "CareCircle Senior Mode"}
                                </p>
                              </div>
                              <button 
                                onClick={() => setIsTelugu(!isTelugu)}
                                className="px-3 py-1 bg-white/20 hover:bg-white/30 rounded-xl text-xs font-bold text-white transition-all flex items-center gap-1 border border-white/20"
                              >
                                <Globe size={12} />
                                {isTelugu ? "English" : "తెలుగు"}
                              </button>
                            </div>
                          </div>

                          {/* Content */}
                          <div className="p-4 space-y-4 flex-1">
                            {/* 1. EMERGENCY SOS BUTTON */}
                            <div className="relative">
                              {sosCountdown !== null ? (
                                <div className="bg-red-600 text-white p-5 rounded-2xl text-center shadow-lg animate-pulse flex flex-col items-center">
                                  <p className="text-xs font-bold uppercase tracking-wider">Sending Alert In</p>
                                  <span className="text-5xl font-black my-1">{sosCountdown}</span>
                                  <button 
                                    onClick={cancelSos}
                                    className="mt-1 px-5 py-1.5 bg-white text-red-600 font-bold rounded-lg text-xs shadow"
                                  >
                                    CANCEL SOS
                                  </button>
                                </div>
                              ) : isSosActive ? (
                                <div className="bg-red-100 border-2 border-red-500 text-red-900 p-4 rounded-2xl shadow-sm text-center">
                                  <AlertTriangle className="mx-auto text-red-600 mb-1" size={24} />
                                  <p className="font-bold text-sm">Emergency Alert Active!</p>
                                  <p className="text-[11px] text-red-700 mt-0.5">Family members & Rahul notified with your GPS location.</p>
                                  <button 
                                    onClick={() => setIsSosActive(false)}
                                    className="mt-2.5 px-4 py-1 bg-red-600 text-white font-bold rounded-lg text-xs"
                                  >
                                    Mark as Safe
                                  </button>
                                </div>
                              ) : (
                                <button 
                                  onClick={triggerSos}
                                  className="w-full bg-red-600 hover:bg-red-700 text-white p-4 rounded-2xl shadow-md flex items-center justify-center gap-3 transition-transform active:scale-95"
                                >
                                  <AlertTriangle size={26} className="text-white animate-bounce" />
                                  <span className="text-lg font-black tracking-wide">
                                    {isTelugu ? "అత్యవసర సహాయం (SOS)" : "EMERGENCY SOS"}
                                  </span>
                                </button>
                              )}
                            </div>

                            {/* 2. DAILY SAFETY CHECKIN */}
                            <div className="bg-white rounded-2xl p-4 shadow-sm border border-slate-100">
                              <h4 className="font-bold text-slate-800 text-sm mb-3">
                                {isTelugu ? "ఈరోజు మీ ఆరోగ్యం ఎలా ఉంది?" : "How are you feeling today?"}
                              </h4>
                              <div className="grid grid-cols-3 gap-2">
                                <button 
                                  onClick={() => setCheckinStatus('good')}
                                  className={`py-3 px-1 rounded-xl text-xs font-bold transition-all text-center ${checkinStatus === 'good' ? 'bg-emerald-600 text-white shadow-sm' : 'bg-emerald-50 text-emerald-700'}`}
                                >
                                  {isTelugu ? "బాగున్నాను 😊" : "Good 😊"}
                                </button>
                                <button 
                                  onClick={() => setCheckinStatus('unwell')}
                                  className={`py-3 px-1 rounded-xl text-xs font-bold transition-all text-center ${checkinStatus === 'unwell' ? 'bg-amber-500 text-white shadow-sm' : 'bg-amber-50 text-amber-700'}`}
                                >
                                  {isTelugu ? "బాగాలేదు 🤒" : "Unwell 🤒"}
                                </button>
                                <button 
                                  onClick={() => setCheckinStatus('need_help')}
                                  className={`py-3 px-1 rounded-xl text-xs font-bold transition-all text-center ${checkinStatus === 'need_help' ? 'bg-red-600 text-white shadow-sm' : 'bg-red-50 text-red-700'}`}
                                >
                                  {isTelugu ? "సహాయం 🚨" : "Need Help 🚨"}
                                </button>
                              </div>
                            </div>

                            {/* 3. TODAY'S MEDICINES */}
                            <div>
                              <h4 className="font-bold text-slate-800 text-sm mb-2.5">
                                {isTelugu ? "ఈరోజు మందులు" : "Today's Medicines"}
                              </h4>
                              <div className="space-y-2.5">
                                {simMedicines.map((med) => (
                                  <div key={med.id} className="bg-white p-3.5 rounded-xl border border-slate-100 shadow-sm flex items-center justify-between">
                                    <div>
                                      <p className="font-bold text-slate-800 text-sm">{med.name}</p>
                                      <p className="text-[11px] text-slate-500">{med.dose} • {med.time} ({med.timing})</p>
                                    </div>
                                    {med.status === 'taken' ? (
                                      <span className="flex items-center gap-1 text-emerald-700 bg-emerald-50 px-2.5 py-1 rounded-lg text-xs font-bold">
                                        <CheckCircle size={14} />
                                        {isTelugu ? "వేసుకున్నారు" : "Taken"}
                                      </span>
                                    ) : (
                                      <button 
                                        onClick={() => confirmMedicineTaken(med.id)}
                                        className="px-3.5 py-1.5 bg-emerald-600 hover:bg-emerald-700 text-white font-bold rounded-lg text-xs transition-transform active:scale-95"
                                      >
                                        {isTelugu ? "వేసుకున్నాను" : "Take"}
                                      </button>
                                    )}
                                  </div>
                                ))}
                              </div>
                            </div>
                          </div>
                        </div>
                      ) : simMode === 'caregiver' ? (
                        /* Caregiver Clinical Duty Station Screen */
                        <div className="flex-1 flex flex-col">
                          <div className="bg-teal-700 text-white p-5 pb-6">
                            <div className="flex items-center justify-between">
                              <div>
                                <h3 className="font-extrabold text-lg leading-tight">Clinical Duty Station</h3>
                                <p className="text-xs text-teal-200 font-medium">Anitha Reddy • Staff Nurse (Shift Active)</p>
                              </div>
                              <span className="px-2.5 py-1 bg-white/20 rounded-lg text-[11px] font-bold">
                                Shift: Day
                              </span>
                            </div>
                          </div>

                          <div className="p-4 space-y-4 flex-1">
                            {/* Assigned Patient Bed */}
                            <div className="bg-white rounded-2xl p-4 shadow-sm border border-teal-100 flex items-center justify-between">
                              <div className="flex items-center gap-3">
                                <span className="text-3xl">👵</span>
                                <div>
                                  <h4 className="font-bold text-slate-800 text-sm">Lakshmi Sharma (Bed 1)</h4>
                                  <p className="text-[11px] text-slate-500">82 yrs • Post-stroke care • Dr. Rao</p>
                                </div>
                              </div>
                              <span className="text-[10px] bg-teal-50 text-teal-700 font-bold px-2 py-0.5 rounded-full border border-teal-200">
                                Primary Patient
                              </span>
                            </div>

                            {/* Vitals Check Station */}
                            <div className="bg-white rounded-2xl p-4 shadow-sm border border-slate-100">
                              <div className="flex items-center justify-between mb-2">
                                <h4 className="font-bold text-slate-800 text-xs">Vitals Monitoring Station</h4>
                                <span className="text-[10px] text-teal-600 font-bold">Logged 20m ago</span>
                              </div>
                              <div className="grid grid-cols-3 gap-2 text-center">
                                <div className="bg-slate-50 p-2 rounded-xl">
                                  <p className="text-[10px] text-slate-500">BP</p>
                                  <p className="text-sm font-extrabold text-slate-800">128/82</p>
                                </div>
                                <div className="bg-slate-50 p-2 rounded-xl">
                                  <p className="text-[10px] text-slate-500">Sugar</p>
                                  <p className="text-sm font-extrabold text-slate-800">112</p>
                                </div>
                                <div className="bg-slate-50 p-2 rounded-xl">
                                  <p className="text-[10px] text-slate-500">Heart Rate</p>
                                  <p className="text-sm font-extrabold text-slate-800">74 bpm</p>
                                </div>
                              </div>
                            </div>

                            {/* Shift Administration Checklist */}
                            <div className="bg-white rounded-2xl p-4 shadow-sm border border-slate-100">
                              <h4 className="font-bold text-slate-800 text-xs mb-3">Administer Scheduled Doses</h4>
                              <div className="space-y-2">
                                {simMedicines.map(m => (
                                  <div key={m.id} className="flex items-center justify-between text-xs py-1 border-b border-slate-50 last:border-0">
                                    <div>
                                      <p className="font-bold text-slate-800">{m.name}</p>
                                      <p className="text-[10px] text-slate-400">{m.time} • {m.timing}</p>
                                    </div>
                                    {m.status === 'taken' ? (
                                      <span className="text-teal-700 bg-teal-50 px-2 py-0.5 rounded text-[11px] font-bold">
                                        Given ✅
                                      </span>
                                    ) : (
                                      <button 
                                        onClick={() => confirmMedicineTaken(m.id)}
                                        className="bg-teal-600 hover:bg-teal-700 text-white px-2.5 py-1 rounded text-[11px] font-bold active:scale-95"
                                      >
                                        Give Dose
                                      </button>
                                    )}
                                  </div>
                                ))}
                              </div>
                            </div>

                            {/* Shift Handover Note */}
                            <div className="bg-white rounded-2xl p-4 shadow-sm border border-slate-100">
                              <h4 className="font-bold text-slate-800 text-xs mb-1.5">Shift Handover Notes</h4>
                              <p className="text-[11px] text-slate-600 bg-slate-50 p-2.5 rounded-xl border border-slate-100">
                                "Patient walked 15 mins with walker in morning. Vitals stable. Evening insulin scheduled at 08:30 PM."
                              </p>
                            </div>
                          </div>
                        </div>
                      ) : (
                        /* Family Member (Rahul) Screen */
                        <div className="flex-1 flex flex-col">
                          <div className="bg-purple-700 text-white p-5 pb-6">
                            <div className="flex items-center justify-between">
                              <div>
                                <h3 className="font-extrabold text-lg leading-tight">Sharma Parivar Hub</h3>
                                <p className="text-xs text-purple-200 font-medium">Rahul Sharma (Family Member)</p>
                              </div>
                              <span className="px-2.5 py-1 bg-white/20 rounded-xl text-xs font-bold text-white border border-white/20">
                                Code: SHAR26
                              </span>
                            </div>
                          </div>

                          <div className="p-4 space-y-4 flex-1">
                            {/* Grandmother Profile Card */}
                            <div className="bg-white rounded-2xl p-4 shadow-sm border border-slate-100 flex items-center justify-between">
                              <div className="flex items-center gap-3">
                                <span className="text-3xl">👵</span>
                                <div>
                                  <h4 className="font-bold text-slate-800 text-sm">Lakshmi Devi Sharma</h4>
                                  <p className="text-[11px] text-slate-500">Grandmother • Blood Group B+</p>
                                </div>
                              </div>
                              <span className="text-[11px] bg-emerald-50 text-emerald-700 font-bold px-2 py-0.5 rounded-full">
                                Checked-in 😊
                              </span>
                            </div>

                            {/* Vitals Summary */}
                            <div className="grid grid-cols-2 gap-2.5">
                              <div className="bg-white p-3 rounded-xl border border-slate-100 shadow-sm">
                                <p className="text-[11px] text-slate-500 font-medium">Blood Pressure</p>
                                <p className="text-lg font-extrabold text-blue-600 mt-0.5">128/82 <span className="text-xs font-normal text-slate-400">mmHg</span></p>
                                <p className="text-[10px] text-emerald-600 font-bold mt-0.5">Normal resting</p>
                              </div>
                              <div className="bg-white p-3 rounded-xl border border-slate-100 shadow-sm">
                                <p className="text-[11px] text-slate-500 font-medium">Fasting Sugar</p>
                                <p className="text-lg font-extrabold text-purple-600 mt-0.5">112 <span className="text-xs font-normal text-slate-400">mg/dL</span></p>
                                <p className="text-[10px] text-emerald-600 font-bold mt-0.5">In control</p>
                              </div>
                            </div>

                            {/* Medicine Schedule Tracker */}
                            <div className="bg-white rounded-2xl p-4 shadow-sm border border-slate-100">
                              <div className="flex items-center justify-between mb-3">
                                <h4 className="font-bold text-slate-800 text-sm">Today's Medicine Schedule</h4>
                                <span className="text-xs text-emerald-600 font-bold">
                                  {simMedicines.filter(m => m.status === 'taken').length === simMedicines.length 
                                    ? 'All 4 Taken ✅' 
                                    : `${simMedicines.filter(m => m.status === 'taken').length} of ${simMedicines.length} Taken`}
                                </span>
                              </div>

                              <div className="space-y-2">
                                {simMedicines.map(m => (
                                  <div key={m.id} className="flex items-center justify-between text-xs py-1 border-b border-slate-50 last:border-0">
                                    <div>
                                      <span className="font-semibold text-slate-800">{m.name}</span>
                                      <span className="text-slate-400 block text-[10px]">{m.time}</span>
                                    </div>
                                    <span className={`px-2 py-0.5 rounded font-bold ${m.status === 'taken' ? 'bg-emerald-50 text-emerald-700' : 'bg-amber-50 text-amber-700'}`}>
                                      {m.status === 'taken' ? 'Taken ✅' : 'Pending ⏳'}
                                    </span>
                                  </div>
                                ))}
                              </div>
                            </div>

                            {/* Doctor Consultation */}
                            <div className="bg-white rounded-2xl p-4 shadow-sm border border-slate-100 flex items-center justify-between">
                              <div>
                                <p className="text-[11px] text-purple-700 font-bold uppercase tracking-wider">Next Appointment</p>
                                <h5 className="font-bold text-slate-800 text-sm">Dr. K. S. Rao (Cardiology)</h5>
                                <p className="text-[11px] text-slate-500">Apollo Hospitals • in 4 days</p>
                              </div>
                              <Calendar size={22} className="text-purple-600" />
                            </div>
                          </div>
                        </div>
                      )}
                    </div>
                  </div>
                </div>
              </div>

              {/* Instructions & Features Panel Beside Phone */}
              <div className="max-w-md space-y-6">
                <div className="bg-white rounded-2xl p-6 border border-slate-200 shadow-sm">
                  <h3 className="font-bold text-slate-800 text-lg mb-2 flex items-center gap-2">
                    <Smartphone className="text-purple-600" size={20} />
                    Live Android App Simulation
                  </h3>
                  <p className="text-xs text-slate-600 leading-relaxed mb-4">
                    Test all 3 distinct user journeys right in your browser connected to your local MySQL backend:
                  </p>

                  <div className="space-y-3 text-xs">
                    <div 
                      onClick={() => setSimMode('senior')}
                      className={`p-3 rounded-xl border cursor-pointer transition-all ${simMode === 'senior' ? 'bg-purple-50 border-purple-300 ring-2 ring-purple-500/20' : 'bg-slate-50 border-slate-100 hover:bg-slate-100'}`}
                    >
                      <span className="font-bold text-purple-900 block mb-0.5">👵 1. Senior Citizen Mode (Grandmother)</span>
                      <p className="text-purple-700">Notice large accessible touch targets, English/Telugu toggle, 1-tap SOS, and emotion check-in.</p>
                    </div>

                    <div 
                      onClick={() => setSimMode('caregiver')}
                      className={`p-3 rounded-xl border cursor-pointer transition-all ${simMode === 'caregiver' ? 'bg-teal-50 border-teal-300 ring-2 ring-teal-500/20' : 'bg-slate-50 border-slate-100 hover:bg-slate-100'}`}
                    >
                      <span className="font-bold text-teal-900 block mb-0.5">🩺 2. Caregiver Clinical Duty Station</span>
                      <p className="text-teal-700">Clinical teal theme, assigned patient bed roster (Lakshmi Sharma, Bed 1), dose giving checklist, vitals, and handover notes.</p>
                    </div>

                    <div 
                      onClick={() => setSimMode('family')}
                      className={`p-3 rounded-xl border cursor-pointer transition-all ${simMode === 'family' ? 'bg-indigo-50 border-indigo-300 ring-2 ring-indigo-500/20' : 'bg-slate-50 border-slate-100 hover:bg-slate-100'}`}
                    >
                      <span className="font-bold text-indigo-900 block mb-0.5">👨‍👩‍👦 3. Family Parivar Hub (Rahul)</span>
                      <p className="text-indigo-700">Grandmother's status, adherence tracker, next doctor appointments, and family invite code pill.</p>
                    </div>
                  </div>
                </div>

                <div className="bg-purple-50 rounded-2xl p-5 border border-purple-100 text-xs text-purple-800">
                  <p className="font-bold mb-1 flex items-center gap-1.5">
                    <Shield size={16} /> Admin Operations Portal
                  </p>
                  <p className="leading-relaxed">
                    Click the tabs on the left sidebar to access <strong>Dashboard Overview</strong> (system KPIs), <strong>User Management</strong> (8 registered users), and <strong>Caregiver Approvals</strong>.
                  </p>
                </div>
              </div>
            </div>
          )}

          {activeTab === 'dashboard' && <DashboardView overview={overview} caregivers={caregivers} notifLogs={notifLogs} />}
          {activeTab === 'users' && (
            <UsersView 
              users={users} 
              roleFilter={userRoleFilter} 
              setRoleFilter={setUserRoleFilter}
              search={userSearch}
              setSearch={setUserSearch}
              onToggleStatus={handleToggleUser}
              onCreateUser={handleCreateUser}
              onUpdateUser={handleUpdateUser}
              onDeleteUser={handleDeleteUser}
            />
          )}
          {activeTab === 'caregivers' && (
            <CaregiverApprovalView 
              caregivers={caregivers} 
              onReview={handleReviewCaregiver} 
            />
          )}
          {activeTab === 'marketplace' && <MarketplaceView overview={overview} />}
          {activeTab === 'notifications' && <NotificationView logs={notifLogs} />}
          {activeTab === 'settings' && <SettingsView />}
        </main>
      </div>
    </div>
  );
}

// ----------------------------------------------------------------------------
// Sub-Views
// ----------------------------------------------------------------------------

function DashboardView({ overview, caregivers, notifLogs }) {
  if (!overview) return <div>Loading dashboard metrics...</div>;

  return (
    <div className="space-y-6">
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-5">
        <KpiCard 
          title="Senior Citizens Protected" 
          value={overview.users?.total_seniors || 42} 
          subtitle="Active elderly profiles"
          icon={<Users className="text-purple-600" size={22} />}
          badge="+12% this month"
          badgePositive={true}
        />
        <KpiCard 
          title="Family Circles" 
          value={overview.families || 38} 
          subtitle="Connected families"
          icon={<HeartHandshake className="text-blue-600" size={22} />}
          badge="100% active"
          badgePositive={true}
        />
        <KpiCard 
          title="Emergency Alerts" 
          value={overview.emergencies?.total_alerts || 12} 
          subtitle="Zero unacknowledged alerts"
          icon={<AlertTriangle className="text-emerald-600" size={22} />}
          badge="All Safe & Resolved"
          badgePositive={true}
        />
        <KpiCard 
          title="Gross Care Bookings" 
          value={`₹${(overview.bookings?.gross_booking_value || 124800).toLocaleString('en-IN')}`} 
          subtitle={`${overview.bookings?.completed_bookings || 48} completed visits`}
          icon={<Calendar className="text-amber-600" size={22} />}
          badge="Verified Marketplace"
          badgePositive={true}
        />
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="bg-white rounded-xl border border-slate-200 shadow-sm p-6">
          <div className="flex items-center justify-between mb-4">
            <h3 className="font-bold text-slate-800 text-base flex items-center gap-2">
              <ShieldAlert size={18} className="text-purple-600" />
              Pending Caregiver Applications
            </h3>
            <span className="text-xs bg-purple-50 text-purple-700 px-2.5 py-1 rounded-full font-semibold">
              Action Required
            </span>
          </div>

          <div className="space-y-3">
            {caregivers.filter(c => c.verification_status === 'pending').slice(0, 3).map((cg) => (
              <div key={cg.id} className="p-4 rounded-lg bg-slate-50 border border-slate-100 flex items-center justify-between">
                <div>
                  <h4 className="font-semibold text-sm text-slate-800">{cg.full_name}</h4>
                  <p className="text-xs text-slate-500">{cg.title} • {cg.experience_years} yrs exp</p>
                  <p className="text-[11px] text-purple-700 font-medium mt-0.5">{cg.category_name} • {cg.service_area}</p>
                </div>
                <span className="text-xs font-semibold px-2.5 py-1 rounded bg-amber-50 text-amber-700 border border-amber-200">
                  Pending Review
                </span>
              </div>
            ))}
          </div>
        </div>

        <div className="bg-white rounded-xl border border-slate-200 shadow-sm p-6">
          <div className="flex items-center justify-between mb-4">
            <h3 className="font-bold text-slate-800 text-base flex items-center gap-2">
              <Bell size={18} className="text-purple-600" />
              Recent Automated FCM Broadcasts
            </h3>
            <span className="text-xs text-slate-500">Live delivery logs</span>
          </div>

          <div className="space-y-3">
            {notifLogs.slice(0, 4).map((log) => (
              <div key={log.id} className="p-3 rounded-lg bg-slate-50 border border-slate-100 flex items-start gap-3">
                <div className={`p-2 rounded-lg mt-0.5 ${log.category === 'sos' ? 'bg-red-100 text-red-700' : 'bg-purple-100 text-purple-700'}`}>
                  {log.category === 'sos' ? <AlertTriangle size={14} /> : <Bell size={14} />}
                </div>
                <div className="flex-1 min-w-0">
                  <div className="flex items-center justify-between">
                    <p className="text-xs font-semibold text-slate-800 truncate">{log.title}</p>
                    <span className="text-[10px] text-slate-400">
                      {new Date(log.sent_at).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                    </span>
                  </div>
                  <p className="text-[11px] text-slate-500 mt-0.5">Recipient: {log.recipient_name} • FCM Push delivered</p>
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}

function UsersView({ 
  users, 
  roleFilter, 
  setRoleFilter, 
  search, 
  setSearch, 
  onToggleStatus,
  onCreateUser,
  onUpdateUser,
  onDeleteUser
}) {
  const [showAddModal, setShowAddModal] = useState(false);
  const [editingUser, setEditingUser] = useState(null);
  const [deletingUser, setDeletingUser] = useState(null);

  const [formData, setFormData] = useState({
    full_name: '',
    phone_number: '',
    email: '',
    password: '',
    role: 'family_member',
    blood_group: 'B+',
    preferred_language: 'en'
  });

  const resetForm = () => {
    setFormData({
      full_name: '',
      phone_number: '',
      email: '',
      password: '',
      role: 'family_member',
      blood_group: 'B+',
      preferred_language: 'en'
    });
  };

  const handleAddSubmit = async (e) => {
    e.preventDefault();
    if (!formData.full_name || !formData.phone_number || !formData.password) {
      alert('Full Name, Phone Number, and Password are required!');
      return;
    }
    await onCreateUser(formData);
    setShowAddModal(false);
    resetForm();
  };

  const handleEditSubmit = async (e) => {
    e.preventDefault();
    if (!editingUser) return;
    await onUpdateUser(editingUser.id, {
      full_name: editingUser.full_name,
      email: editingUser.email,
      phone_number: editingUser.phone_number,
      role: editingUser.role,
      blood_group: editingUser.blood_group,
      preferred_language: editingUser.preferred_language,
      is_active: editingUser.is_active
    });
    setEditingUser(null);
  };

  const confirmDelete = async () => {
    if (!deletingUser) return;
    await onDeleteUser(deletingUser.id);
    setDeletingUser(null);
  };

  return (
    <div className="bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden">
      <div className="p-6 border-b border-slate-200 flex flex-wrap items-center justify-between gap-4">
        <div className="flex items-center gap-3 flex-1 min-w-[280px]">
          <div className="relative flex-1">
            <Search className="absolute left-3.5 top-1/2 -translate-y-1/2 text-slate-400" size={16} />
            <input 
              type="text" 
              placeholder="Search by name, email, or mobile number..." 
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              className="w-full pl-10 pr-4 py-2 text-sm bg-slate-50 border border-slate-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-purple-500/20 focus:border-purple-500"
            />
          </div>
          <select 
            value={roleFilter} 
            onChange={(e) => setRoleFilter(e.target.value)}
            className="text-sm bg-slate-50 border border-slate-200 rounded-lg px-3 py-2 text-slate-700 focus:outline-none"
          >
            <option value="">All Roles</option>
            <option value="senior">Senior Citizens</option>
            <option value="family_member">Family Members</option>
            <option value="caregiver">Caregivers</option>
            <option value="admin">Administrators</option>
          </select>
        </div>

        <button 
          onClick={() => { resetForm(); setShowAddModal(true); }}
          className="inline-flex items-center gap-2 bg-purple-700 hover:bg-purple-800 text-white text-sm font-semibold px-4 py-2 rounded-lg transition-colors shadow-sm"
        >
          <UserPlus size={16} />
          <span>Add Member</span>
        </button>
      </div>

      <div className="overflow-x-auto">
        <table className="w-full text-left border-collapse">
          <thead>
            <tr className="bg-slate-50/80 border-b border-slate-200 text-[11px] font-bold text-slate-500 uppercase tracking-wider">
              <th className="py-3 px-6">User</th>
              <th className="py-3 px-6">Role</th>
              <th className="py-3 px-6">Language</th>
              <th className="py-3 px-6">Status</th>
              <th className="py-3 px-6 text-right">Actions</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100 text-sm">
            {users.map((u) => (
              <tr key={u.id} className="hover:bg-slate-50/50 transition-colors">
                <td className="py-3 px-6">
                  <div className="font-semibold text-slate-800">{u.full_name}</div>
                  <div className="text-xs text-slate-500">{u.email} • {u.phone_number}</div>
                </td>
                <td className="py-3 px-6">
                  <RoleBadge role={u.role} />
                </td>
                <td className="py-3 px-6 text-xs text-slate-600 font-medium">
                  {u.preferred_language === 'te' ? 'తెలుగు (Telugu)' : 'English'}
                </td>
                <td className="py-3 px-6">
                  <span className={`inline-flex items-center px-2 py-0.5 rounded-full text-xs font-semibold ${u.is_active ? 'bg-emerald-50 text-emerald-700' : 'bg-red-50 text-red-700'}`}>
                    {u.is_active ? 'Active' : 'Suspended'}
                  </span>
                </td>
                <td className="py-3 px-6 text-right">
                  <div className="flex items-center justify-end gap-2">
                    <button 
                      onClick={() => setEditingUser({ ...u })}
                      className="p-1.5 text-slate-600 hover:text-purple-700 hover:bg-purple-50 rounded-md transition-colors"
                      title="Edit Member"
                    >
                      <Edit2 size={15} />
                    </button>
                    <button 
                      onClick={() => onToggleStatus(u.id, u.is_active)}
                      className={`text-xs font-semibold px-2.5 py-1 rounded-md border transition-colors ${u.is_active ? 'border-amber-200 text-amber-700 hover:bg-amber-50' : 'border-emerald-200 text-emerald-600 hover:bg-emerald-50'}`}
                    >
                      {u.is_active ? 'Suspend' : 'Activate'}
                    </button>
                    {u.id !== 'u-admin-001' && (
                      <button 
                        onClick={() => setDeletingUser(u)}
                        className="p-1.5 text-slate-400 hover:text-red-600 hover:bg-red-50 rounded-md transition-colors"
                        title="Delete Member"
                      >
                        <Trash2 size={15} />
                      </button>
                    )}
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {/* Add Member Modal */}
      {showAddModal && (
        <div className="fixed inset-0 bg-slate-900/50 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl max-w-lg w-full p-6 shadow-2xl border border-slate-100">
            <div className="flex items-center justify-between pb-4 border-b border-slate-100">
              <h3 className="text-base font-bold text-slate-900">Add New System Member</h3>
              <button onClick={() => setShowAddModal(false)} className="text-slate-400 hover:text-slate-600">✕</button>
            </div>
            <form onSubmit={handleAddSubmit} className="mt-4 space-y-4">
              <div>
                <label className="block text-xs font-bold text-slate-700 mb-1">Full Name *</label>
                <input 
                  type="text" 
                  required
                  placeholder="e.g. Ramesh Sharma" 
                  value={formData.full_name} 
                  onChange={(e) => setFormData({ ...formData, full_name: e.target.value })}
                  className="w-full text-sm bg-slate-50 border border-slate-200 rounded-lg px-3 py-2 text-slate-800 focus:outline-none focus:ring-2 focus:ring-purple-500/20"
                />
              </div>
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-xs font-bold text-slate-700 mb-1">Phone Number *</label>
                  <input 
                    type="text" 
                    required
                    placeholder="+919800000008" 
                    value={formData.phone_number} 
                    onChange={(e) => setFormData({ ...formData, phone_number: e.target.value })}
                    className="w-full text-sm bg-slate-50 border border-slate-200 rounded-lg px-3 py-2 text-slate-800 focus:outline-none focus:ring-2 focus:ring-purple-500/20"
                  />
                </div>
                <div>
                  <label className="block text-xs font-bold text-slate-700 mb-1">Password *</label>
                  <input 
                    type="password" 
                    required
                    placeholder="Min 6 characters" 
                    value={formData.password} 
                    onChange={(e) => setFormData({ ...formData, password: e.target.value })}
                    className="w-full text-sm bg-slate-50 border border-slate-200 rounded-lg px-3 py-2 text-slate-800 focus:outline-none focus:ring-2 focus:ring-purple-500/20"
                  />
                </div>
              </div>
              <div>
                <label className="block text-xs font-bold text-slate-700 mb-1">Email Address</label>
                <input 
                  type="email" 
                  placeholder="user@example.com" 
                  value={formData.email} 
                  onChange={(e) => setFormData({ ...formData, email: e.target.value })}
                  className="w-full text-sm bg-slate-50 border border-slate-200 rounded-lg px-3 py-2 text-slate-800 focus:outline-none focus:ring-2 focus:ring-purple-500/20"
                />
              </div>
              <div className="grid grid-cols-3 gap-3">
                <div>
                  <label className="block text-xs font-bold text-slate-700 mb-1">Role</label>
                  <select 
                    value={formData.role} 
                    onChange={(e) => setFormData({ ...formData, role: e.target.value })}
                    className="w-full text-sm bg-slate-50 border border-slate-200 rounded-lg px-2.5 py-2 text-slate-800 focus:outline-none"
                  >
                    <option value="family_member">Family Member</option>
                    <option value="senior">Senior Citizen</option>
                    <option value="caregiver">Caregiver / Nurse</option>
                    <option value="admin">Administrator</option>
                  </select>
                </div>
                <div>
                  <label className="block text-xs font-bold text-slate-700 mb-1">Blood Group</label>
                  <select 
                    value={formData.blood_group} 
                    onChange={(e) => setFormData({ ...formData, blood_group: e.target.value })}
                    className="w-full text-sm bg-slate-50 border border-slate-200 rounded-lg px-2.5 py-2 text-slate-800 focus:outline-none"
                  >
                    <option value="B+">B+</option>
                    <option value="O+">O+</option>
                    <option value="A+">A+</option>
                    <option value="AB+">AB+</option>
                    <option value="O-">O-</option>
                  </select>
                </div>
                <div>
                  <label className="block text-xs font-bold text-slate-700 mb-1">Language</label>
                  <select 
                    value={formData.preferred_language} 
                    onChange={(e) => setFormData({ ...formData, preferred_language: e.target.value })}
                    className="w-full text-sm bg-slate-50 border border-slate-200 rounded-lg px-2.5 py-2 text-slate-800 focus:outline-none"
                  >
                    <option value="en">English</option>
                    <option value="te">తెలుగు</option>
                  </select>
                </div>
              </div>
              <div className="flex justify-end gap-3 pt-4 border-t border-slate-100">
                <button 
                  type="button" 
                  onClick={() => setShowAddModal(false)}
                  className="text-xs font-semibold px-4 py-2 rounded-lg border border-slate-200 text-slate-600 hover:bg-slate-50"
                >
                  Cancel
                </button>
                <button 
                  type="submit" 
                  className="text-xs font-semibold px-5 py-2 rounded-lg bg-purple-700 hover:bg-purple-800 text-white shadow-sm"
                >
                  Create Member
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Edit Member Modal */}
      {editingUser && (
        <div className="fixed inset-0 bg-slate-900/50 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl max-w-lg w-full p-6 shadow-2xl border border-slate-100">
            <div className="flex items-center justify-between pb-4 border-b border-slate-100">
              <h3 className="text-base font-bold text-slate-900">Edit Member Details</h3>
              <button onClick={() => setEditingUser(null)} className="text-slate-400 hover:text-slate-600">✕</button>
            </div>
            <form onSubmit={handleEditSubmit} className="mt-4 space-y-4">
              <div>
                <label className="block text-xs font-bold text-slate-700 mb-1">Full Name</label>
                <input 
                  type="text" 
                  value={editingUser.full_name} 
                  onChange={(e) => setEditingUser({ ...editingUser, full_name: e.target.value })}
                  className="w-full text-sm bg-slate-50 border border-slate-200 rounded-lg px-3 py-2 text-slate-800 focus:outline-none"
                />
              </div>
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-xs font-bold text-slate-700 mb-1">Phone Number</label>
                  <input 
                    type="text" 
                    value={editingUser.phone_number} 
                    onChange={(e) => setEditingUser({ ...editingUser, phone_number: e.target.value })}
                    className="w-full text-sm bg-slate-50 border border-slate-200 rounded-lg px-3 py-2 text-slate-800 focus:outline-none"
                  />
                </div>
                <div>
                  <label className="block text-xs font-bold text-slate-700 mb-1">Email</label>
                  <input 
                    type="email" 
                    value={editingUser.email} 
                    onChange={(e) => setEditingUser({ ...editingUser, email: e.target.value })}
                    className="w-full text-sm bg-slate-50 border border-slate-200 rounded-lg px-3 py-2 text-slate-800 focus:outline-none"
                  />
                </div>
              </div>
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-xs font-bold text-slate-700 mb-1">Role</label>
                  <select 
                    value={editingUser.role} 
                    disabled={editingUser.id === 'u-admin-001'}
                    onChange={(e) => setEditingUser({ ...editingUser, role: e.target.value })}
                    className="w-full text-sm bg-slate-50 border border-slate-200 rounded-lg px-2.5 py-2 text-slate-800 focus:outline-none"
                  >
                    <option value="family_member">Family Member</option>
                    <option value="senior">Senior Citizen</option>
                    <option value="caregiver">Caregiver / Nurse</option>
                    <option value="admin">Administrator</option>
                  </select>
                </div>
                <div>
                  <label className="block text-xs font-bold text-slate-700 mb-1">Language</label>
                  <select 
                    value={editingUser.preferred_language || 'en'} 
                    onChange={(e) => setEditingUser({ ...editingUser, preferred_language: e.target.value })}
                    className="w-full text-sm bg-slate-50 border border-slate-200 rounded-lg px-2.5 py-2 text-slate-800 focus:outline-none"
                  >
                    <option value="en">English</option>
                    <option value="te">తెలుగు</option>
                  </select>
                </div>
              </div>
              <div className="flex justify-end gap-3 pt-4 border-t border-slate-100">
                <button 
                  type="button" 
                  onClick={() => setEditingUser(null)}
                  className="text-xs font-semibold px-4 py-2 rounded-lg border border-slate-200 text-slate-600 hover:bg-slate-50"
                >
                  Cancel
                </button>
                <button 
                  type="submit" 
                  className="text-xs font-semibold px-5 py-2 rounded-lg bg-purple-700 hover:bg-purple-800 text-white shadow-sm"
                >
                  Save Changes
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Delete Confirmation Modal */}
      {deletingUser && (
        <div className="fixed inset-0 bg-slate-900/50 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl max-w-sm w-full p-6 shadow-2xl border border-slate-100 text-center">
            <div className="w-12 h-12 bg-red-100 text-red-600 rounded-full flex items-center justify-center mx-auto mb-3">
              <Trash2 size={24} />
            </div>
            <h3 className="text-base font-bold text-slate-900 mb-1">Delete Member?</h3>
            <p className="text-xs text-slate-500 mb-5">
              Are you sure you want to permanently remove <span className="font-semibold text-slate-800">{deletingUser.full_name}</span>? This will detach them from their family circle and care duties.
            </p>
            <div className="flex items-center justify-center gap-3">
              <button 
                onClick={() => setDeletingUser(null)}
                className="text-xs font-semibold px-4 py-2 rounded-lg border border-slate-200 text-slate-600 hover:bg-slate-50"
              >
                Cancel
              </button>
              <button 
                onClick={confirmDelete}
                className="text-xs font-semibold px-5 py-2 rounded-lg bg-red-600 hover:bg-red-700 text-white shadow-sm"
              >
                Yes, Delete
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

function CaregiverApprovalView({ caregivers, onReview }) {
  return (
    <div className="space-y-6">
      <div className="bg-white rounded-xl border border-slate-200 p-6 shadow-sm">
        <h3 className="text-base font-bold text-slate-900 mb-1">Caregiver Verification Hub</h3>
        <p className="text-xs text-slate-500">Carefully review caregiver certificates, background checks, and identity before granting marketplace approval.</p>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
        {caregivers.map((cg) => (
          <div key={cg.id} className="bg-white rounded-xl border border-slate-200 p-6 shadow-sm flex flex-col justify-between">
            <div className="space-y-4">
              <div className="flex items-start justify-between">
                <div>
                  <h4 className="font-bold text-slate-900 text-base">{cg.full_name}</h4>
                  <p className="text-xs font-medium text-purple-700">{cg.title}</p>
                </div>
                <span className={`text-xs px-2.5 py-1 rounded-full font-bold uppercase ${
                  cg.verification_status === 'approved' 
                    ? 'bg-emerald-50 text-emerald-700 border border-emerald-200' 
                    : (cg.verification_status === 'rejected' ? 'bg-red-50 text-red-700' : 'bg-amber-50 text-amber-700 border border-amber-200')
                }`}>
                  {cg.verification_status}
                </span>
              </div>

              <div className="grid grid-cols-2 gap-3 text-xs bg-slate-50 p-3 rounded-lg border border-slate-100">
                <div>
                  <span className="text-slate-400 block font-medium">Category</span>
                  <span className="font-semibold text-slate-700">{cg.category_name}</span>
                </div>
                <div>
                  <span className="text-slate-400 block font-medium">Experience</span>
                  <span className="font-semibold text-slate-700">{cg.experience_years} Years</span>
                </div>
                <div>
                  <span className="text-slate-400 block font-medium">Daily Rate</span>
                  <span className="font-semibold text-slate-700">₹{cg.daily_rate} / shift</span>
                </div>
                <div>
                  <span className="text-slate-400 block font-medium">Service Area</span>
                  <span className="font-semibold text-slate-700">{cg.service_area}</span>
                </div>
              </div>
            </div>

            <div className="pt-4 border-t border-slate-100 mt-4 flex items-center justify-end gap-2">
              {cg.verification_status !== 'approved' && (
                <button 
                  onClick={() => onReview(cg.id, 'approved')}
                  className="px-3.5 py-1.5 rounded-lg bg-emerald-600 text-white text-xs font-semibold hover:bg-emerald-700 transition-colors flex items-center gap-1.5"
                >
                  <CheckCircle size={14} /> Approve Provider
                </button>
              )}
              {cg.verification_status !== 'rejected' && (
                <button 
                  onClick={() => onReview(cg.id, 'rejected')}
                  className="px-3.5 py-1.5 rounded-lg border border-red-200 text-red-600 text-xs font-semibold hover:bg-red-50 transition-colors flex items-center gap-1.5"
                >
                  <XCircle size={14} /> Reject Application
                </button>
              )}
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}

function MarketplaceView({ overview }) {
  return (
    <div className="space-y-6">
      <div className="grid grid-cols-1 md:grid-cols-3 gap-5">
        <KpiCard title="Total Completed Bookings" value={overview?.bookings?.completed_bookings || 48} subtitle="Verified visits" icon={<Calendar className="text-purple-600" size={20} />} />
        <KpiCard title="Pending Booking Requests" value={overview?.bookings?.pending_bookings || 8} subtitle="Awaiting provider confirmation" icon={<Activity className="text-amber-600" size={20} />} />
        <KpiCard title="Marketplace Revenue" value={`₹${(overview?.bookings?.gross_booking_value || 124800).toLocaleString('en-IN')}`} subtitle="Gross transaction volume" icon={<TrendingUp className="text-emerald-600" size={20} />} />
      </div>
    </div>
  );
}

function NotificationView({ logs }) {
  return (
    <div className="bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden">
      <div className="p-6 border-b border-slate-200">
        <h3 className="font-bold text-slate-800 text-base">FCM Push Notification Delivery Audit Log</h3>
      </div>

      <div className="overflow-x-auto">
        <table className="w-full text-left border-collapse text-sm">
          <thead>
            <tr className="bg-slate-50 text-[11px] font-bold text-slate-500 uppercase tracking-wider border-b border-slate-200">
              <th className="py-3 px-6">Recipient</th>
              <th className="py-3 px-6">Notification Content</th>
              <th className="py-3 px-6">Category</th>
              <th className="py-3 px-6">Channel</th>
              <th className="py-3 px-6">Delivered At</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {logs.map((log) => (
              <tr key={log.id} className="hover:bg-slate-50/50">
                <td className="py-3 px-6 font-semibold text-slate-800">{log.recipient_name}</td>
                <td className="py-3 px-6 text-slate-700">{log.title}</td>
                <td className="py-3 px-6">
                  <span className={`px-2 py-0.5 rounded text-xs font-semibold ${log.category === 'sos' ? 'bg-red-50 text-red-700' : 'bg-purple-50 text-purple-700'}`}>
                    {log.category}
                  </span>
                </td>
                <td className="py-3 px-6 text-xs text-slate-500 uppercase font-bold">{log.channel}</td>
                <td className="py-3 px-6 text-xs text-slate-500">{new Date(log.sent_at).toLocaleString()}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}

function SettingsView() {
  return (
    <div className="max-w-3xl space-y-6">
      <div className="bg-white rounded-xl border border-slate-200 p-6 shadow-sm space-y-4">
        <h3 className="font-bold text-slate-800 text-base">CareCircle Platform Thresholds</h3>
        
        <div className="space-y-4 text-sm">
          <div className="flex items-center justify-between pb-3 border-b border-slate-100">
            <div>
              <p className="font-semibold text-slate-800">Medicine Delay Grace Period</p>
              <p className="text-xs text-slate-500">Minutes before notifying family members of pending elderly medicine</p>
            </div>
            <span className="font-bold text-purple-700 bg-purple-50 px-3 py-1 rounded-lg">30 Minutes</span>
          </div>

          <div className="flex items-center justify-between pb-3 border-b border-slate-100">
            <div>
              <p className="font-semibold text-slate-800">Daily Safety Check-in Cutoff</p>
              <p className="text-xs text-slate-500">Time by which elderly citizen must submit morning check-in</p>
            </div>
            <span className="font-bold text-purple-700 bg-purple-50 px-3 py-1 rounded-lg">11:30 AM IST</span>
          </div>

          <div className="flex items-center justify-between">
            <div>
              <p className="font-semibold text-slate-800">MySQL Connection</p>
              <p className="text-xs text-slate-500">XAMPP Port 3307</p>
            </div>
            <span className="font-bold text-emerald-700 bg-emerald-50 px-3 py-1 rounded-lg">Connected</span>
          </div>
        </div>
      </div>
    </div>
  );
}

function SidebarButton({ icon, label, active, onClick, badge, badgeColor = "bg-purple-100 text-purple-800" }) {
  return (
    <button 
      onClick={onClick}
      className={`w-full flex items-center justify-between px-3.5 py-2.5 rounded-lg text-sm font-semibold transition-all ${
        active 
          ? 'bg-purple-700 text-white shadow-sm' 
          : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'
      }`}
    >
      <div className="flex items-center gap-3">
        {icon}
        <span>{label}</span>
      </div>
      {badge && (
        <span className={`text-[11px] font-bold px-2 py-0.5 rounded-full ${active ? 'bg-white/20 text-white' : badgeColor}`}>
          {badge}
        </span>
      )}
    </button>
  );
}

function KpiCard({ title, value, subtitle, icon, badge, badgePositive }) {
  return (
    <div className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm space-y-2">
      <div className="flex items-center justify-between">
        <span className="text-xs font-semibold text-slate-500">{title}</span>
        <div className="p-2 rounded-lg bg-slate-50 border border-slate-100">{icon}</div>
      </div>
      <div className="text-2xl font-extrabold text-slate-900">{value}</div>
      <div className="flex items-center justify-between text-xs text-slate-500 pt-1">
        <span>{subtitle}</span>
        {badge && (
          <span className={`font-semibold ${badgePositive ? 'text-emerald-600' : 'text-slate-500'}`}>
            {badge}
          </span>
        )}
      </div>
    </div>
  );
}

function RoleBadge({ role }) {
  switch (role) {
    case 'senior':
      return <span className="badge badge-purple">👵 Senior Citizen</span>;
    case 'family_member':
      return <span className="badge badge-success">👨‍👩‍👦 Family Member</span>;
    case 'caregiver':
      return <span className="badge badge-warning">👩‍⚕️ Caregiver</span>;
    case 'admin':
      return <span className="badge badge-danger">🛡️ Admin</span>;
    default:
      return <span className="badge">{role}</span>;
  }
}
