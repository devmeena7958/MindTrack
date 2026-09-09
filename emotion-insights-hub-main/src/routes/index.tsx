import { createFileRoute, useNavigate, redirect } from "@tanstack/react-router";
import { useEffect, useMemo, useState } from "react";
import {
  getToken,
  loginUser,
  registerUser,
  getJournalEntries,
  createJournalEntry,
  getAnalyticsOverview,
  getEmotionTimeline,
  getHabits,
  getGoals,
  getWeeklyCoachAnalysis,
  JournalEntryResponse,
  AnalyticsOverviewResponse,
  HabitResponse,
  GoalResponse,
} from "@/lib/api";
import {
  Activity,
  ArrowUpRight,
  BarChart3,
  BookOpen,
  CalendarDays,
  Check,
  ChevronDown,
  CircleHelp,
  Clock3,
  Flame,
  Goal,
  HeartPulse,
  Home,
  Leaf,
  Menu,
  MessageCircle,
  MoreHorizontal,
  PenLine,
  Plus,
  Search,
  Settings,
  Sparkles,
  Target,
  TrendingUp,
  UserRound,
  X,
  Zap,
} from "lucide-react";

import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Progress } from "@/components/ui/progress";
import { Textarea } from "@/components/ui/textarea";

export const Route = createFileRoute("/")({
  beforeLoad: () => {
    if (!getToken()) {
      throw redirect({
        to: "/login",
      });
    }
  },
  head: () => ({
    meta: [
      { title: "MindTrack — Your mental wellness dashboard" },
      {
        name: "description",
        content: "A calm space to reflect, understand your patterns, and keep moving forward.",
      },
      { property: "og:title", content: "MindTrack — Your mental wellness dashboard" },
      {
        property: "og:description",
        content: "Reflect on your day and keep your wellbeing moving in the right direction.",
      },
      { property: "og:type", content: "website" },
      { name: "twitter:card", content: "summary_large_image" },
    ],
  }),
  component: Index,
});

type NavItem = { label: string; icon: typeof Home };

const navItems: NavItem[] = [
  { label: "Overview", icon: Home },
  { label: "Journal", icon: BookOpen },
  { label: "Insights", icon: BarChart3 },
  { label: "Habits", icon: Leaf },
  { label: "Goals", icon: Goal },
];

const moodPoints = [
  { day: "Mon", value: 6.2 },
  { day: "Tue", value: 7.4 },
  { day: "Wed", value: 6.8 },
  { day: "Thu", value: 8.1 },
  { day: "Fri", value: 7.1 },
  { day: "Sat", value: 8.4 },
  { day: "Sun", value: 8.9 },
];

const initialEntries = [
  {
    id: "1",
    date: "Today, 9:42 AM",
    content: "Finished my presentation early and made time for a quiet walk. Feeling proud of how I balanced both.",
    emotion: "Accomplished",
    score: 9,
    status: "COMPLETED",
    tone: "mint",
  },
  {
    id: "2",
    date: "Yesterday, 8:16 PM",
    content: "A slower day than planned. I noticed I felt better after stepping away from my screen for a while.",
    emotion: "Calm",
    score: 7,
    status: "COMPLETED",
    tone: "lavender",
  },
  {
    id: "3",
    date: "Sep 6, 7:28 PM",
    content: "Lots on my mind, but writing it down helped me see what I can actually control this week.",
    emotion: "Reflective",
    score: 6,
    status: "PROCESSING",
    tone: "peach",
  },
];

const goals = [
  { title: "Make space for movement", category: "HEALTH", deadline: "Sep 30", progress: 72, color: "mint" },
  { title: "Finish portfolio refresh", category: "CAREER", deadline: "Sep 20", progress: 48, color: "sky" },
  { title: "Read before bed", category: "PERSONAL", deadline: "Oct 04", progress: 84, color: "lavender" },
];

const habits = [
  { name: "Morning walk", days: "5 / 7 days", value: 71, icon: Activity, color: "mint" },
  { name: "Meditation", days: "4 / 7 days", value: 57, icon: HeartPulse, color: "lavender" },
  { name: "Screen-free evening", days: "3 / 7 days", value: 43, icon: Zap, color: "peach" },
];

function Index() {
  const navigate = useNavigate({ from: "/" });
  const [activeNav, setActiveNav] = useState("Overview");
  const [mobileNavOpen, setMobileNavOpen] = useState(false);
  const [isJournalOpen, setIsJournalOpen] = useState(false);
  const [journalText, setJournalText] = useState("");
  const [entries, setEntries] = useState(initialEntries);
  const [range, setRange] = useState("This week");
  const [overview, setOverview] = useState<AnalyticsOverviewResponse | null>(null);
  const [backendGoals, setBackendGoals] = useState<GoalResponse[]>([]);
  const [backendHabits, setBackendHabits] = useState<HabitResponse[]>([]);
  const [coachAnalysis, setCoachAnalysis] = useState<string>("");
  const [isConnected, setIsConnected] = useState<boolean>(false);
  const [isSaving, setIsSaving] = useState<boolean>(false);

  const greeting = useMemo(() => {
    const hour = new Date().getHours();
    if (hour < 12) return "Good morning";
    if (hour < 18) return "Good afternoon";
    return "Good evening";
  }, []);

  const loadData = async () => {
    try {
      // Auth is handled by beforeLoad in the Route definition

      const [apiEntries, apiOverview, apiGoals, apiHabits, apiCoach] = await Promise.allSettled([
        getJournalEntries(),
        getAnalyticsOverview(),
        getGoals(),
        getHabits(),
        getWeeklyCoachAnalysis(),
      ]);

      if (apiEntries.status === "fulfilled" && Array.isArray(apiEntries.value)) {
        setIsConnected(true);
        const mapped = apiEntries.value.map((e) => ({
          id: e.id,
          date: new Date(e.createdAt).toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" }),
          content: e.content,
          emotion: e.aiResponse?.primaryEmotion || "Processing...",
          score: e.aiResponse?.sentimentScore || 0,
          status: e.analysisStatus || "PENDING",
          tone: "mint",
        }));
        setEntries(mapped);
      }

      if (apiOverview.status === "fulfilled") setOverview(apiOverview.value);
      if (apiGoals.status === "fulfilled" && Array.isArray(apiGoals.value)) setBackendGoals(apiGoals.value);
      if (apiHabits.status === "fulfilled" && Array.isArray(apiHabits.value)) setBackendHabits(apiHabits.value);
      if (apiCoach.status === "fulfilled" && typeof apiCoach.value === "string") setCoachAnalysis(apiCoach.value);
    } catch (err) {
      console.warn("Backend connection pending or using fallback mode:", err);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleSaveJournal = async () => {
    const trimmedText = journalText.trim();
    if (!trimmedText) return;

    setIsSaving(true);
    try {
      if (getToken()) {
        await createJournalEntry(trimmedText);
        await loadData();
      } else {
        setEntries((current) => [
          {
            id: String(Date.now()),
            date: "Just now",
            content: trimmedText,
            emotion: "Pending analysis",
            score: 0,
            status: "PENDING",
            tone: "sky",
          },
          ...current,
        ]);
      }
    } catch (err) {
      console.error("Failed to save entry to Spring Boot backend:", err);
    } finally {
      setIsSaving(false);
      setJournalText("");
      setIsJournalOpen(false);
    }
  };

  return (
    <div className="min-h-screen bg-background text-foreground">
      <aside className="fixed inset-y-0 left-0 z-30 hidden w-[248px] flex-col border-r border-border/70 bg-sidebar px-5 py-7 lg:flex">
        <Logo />
        <div className="mt-12 flex flex-1 flex-col">
          <p className="mb-3 px-3 text-[10px] font-bold uppercase tracking-[0.18em] text-muted-foreground/75">Workspace</p>
          <nav className="space-y-1" aria-label="Primary navigation">
            {navItems.map((item) => (
              <NavButton key={item.label} item={item} active={activeNav === item.label} onClick={() => setActiveNav(item.label)} />
            ))}
          </nav>
          <div className="my-7 h-px bg-border/70" />
          <p className="mb-3 px-3 text-[10px] font-bold uppercase tracking-[0.18em] text-muted-foreground/75">Support</p>
          <nav className="space-y-1">
            <NavButton item={{ label: "Settings", icon: Settings }} active={false} onClick={() => undefined} />
            <NavButton item={{ label: "Help center", icon: CircleHelp }} active={false} onClick={() => undefined} />
          </nav>
          <div className="mt-auto rounded-2xl bg-primary p-4 text-primary-foreground shadow-sm">
            <div className="mb-3 flex h-9 w-9 items-center justify-center rounded-xl bg-primary-foreground/15">
              <Sparkles className="h-4 w-4" />
            </div>
            <p className="text-sm font-semibold">Your weekly reflection</p>
            <p className="mt-1 text-xs leading-5 text-primary-foreground/70">See what your week is trying to tell you.</p>
            <Button variant="secondary" size="sm" className="mt-4 w-full border-0 bg-primary-foreground text-primary hover:bg-primary-foreground/90">
              Open coach <ArrowUpRight className="h-3.5 w-3.5" />
            </Button>
          </div>
        </div>
      </aside>

      {mobileNavOpen && (
        <div className="fixed inset-0 z-40 bg-foreground/20 lg:hidden" onClick={() => setMobileNavOpen(false)}>
          <aside className="flex h-full w-[270px] flex-col bg-sidebar px-5 py-7 shadow-xl" onClick={(event) => event.stopPropagation()}>
            <div className="flex items-center justify-between"><Logo /><Button variant="ghost" size="icon" onClick={() => setMobileNavOpen(false)} aria-label="Close navigation"><X /></Button></div>
            <nav className="mt-12 space-y-1" aria-label="Mobile navigation">
              {navItems.map((item) => <NavButton key={item.label} item={item} active={activeNav === item.label} onClick={() => { setActiveNav(item.label); setMobileNavOpen(false); }} />)}
            </nav>
          </aside>
        </div>
      )}

      <main className="lg:pl-[248px]">
        <header className="sticky top-0 z-20 border-b border-border/60 bg-background/90 px-5 py-4 backdrop-blur-md sm:px-8 lg:px-12">
          <div className="mx-auto flex max-w-[1450px] items-center justify-between">
            <div className="flex items-center gap-3">
              <Button variant="ghost" size="icon" className="lg:hidden" onClick={() => setMobileNavOpen(true)} aria-label="Open navigation"><Menu /></Button>
              <div className="relative hidden sm:block"><Search className="pointer-events-none absolute left-3 top-2.5 h-4 w-4 text-muted-foreground" /><input className="h-9 w-[220px] rounded-lg border border-border bg-card pl-9 pr-3 text-sm outline-none transition focus:border-primary/50 focus:ring-2 focus:ring-ring/20" placeholder="Search your entries" /></div>
            </div>
            <div className="flex items-center gap-3">
              <Button variant="ghost" size="icon" className="sm:hidden" aria-label="Search"><Search /></Button>
              <Button variant="ghost" size="icon" aria-label="Notifications"><MessageCircle /></Button>
              <div className="flex items-center gap-2 border-l border-border pl-3 sm:pl-4">
                <div className="flex h-8 w-8 items-center justify-center rounded-full bg-primary/10 text-xs font-bold text-primary">JD</div>
                <div className="hidden text-left sm:block"><p className="text-xs font-semibold leading-4">Jordan Davis</p><p className="text-[11px] text-muted-foreground">Free plan</p></div>
                <ChevronDown className="hidden h-4 w-4 text-muted-foreground sm:block" />
              </div>
            </div>
          </div>
        </header>

        <div className="mx-auto max-w-[1450px] px-5 py-8 sm:px-8 lg:px-12 lg:py-10">
          <section className="mb-8 flex flex-col justify-between gap-6 md:flex-row md:items-end">
            <div>
              <p className="mb-2 text-sm font-medium text-primary">Sunday, September 8, 2026</p>
              <h1 className="font-display text-3xl font-semibold tracking-tight text-foreground sm:text-4xl">{greeting}, Jordan <span aria-hidden="true">✦</span></h1>
              <p className="mt-3 max-w-lg text-sm leading-6 text-muted-foreground">A little check-in with yourself can change the shape of your whole day.</p>
            </div>
            <Button size="lg" className="self-start rounded-xl px-5 shadow-sm md:self-auto" onClick={() => setIsJournalOpen(true)}><PenLine /> Write in your journal</Button>
          </section>

          <section className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
            <StatCard label="Current streak" value={`${overview?.currentStreak || 0} days`} note="Keep your rhythm going" icon={Flame} accent="peach" trend="~" />
            <StatCard label="Average mood" value={`${overview?.averageSentiment?.toFixed(1) || 0} / 10`} note="Based on your reflections" icon={HeartPulse} accent="mint" trend="~" />
            <StatCard label="Energy level" value={`${overview?.averageEnergy?.toFixed(1) || 0} / 10`} note="Your steady baseline" icon={Zap} accent="sky" trend="~" />
            <StatCard label="Journal entries" value={`${overview?.totalEntries || 0}`} note="Total entries" icon={BookOpen} accent="lavender" trend="~" />
          </section>

          <section className="mt-6 grid gap-6 xl:grid-cols-[minmax(0,1.45fr)_minmax(330px,0.85fr)]">
            <Card className="overflow-hidden border-border/70 shadow-card">
              <CardHeader className="flex-row items-center justify-between space-y-0 pb-2">
                <div><CardTitle className="text-base">Your mood over time</CardTitle><p className="mt-1 text-xs text-muted-foreground">A gentle view of your emotional patterns</p></div>
                <select aria-label="Mood chart range" value={range} onChange={(event) => setRange(event.target.value)} className="h-8 rounded-lg border border-border bg-background px-2 text-xs font-medium text-foreground outline-none"><option>This week</option><option>This month</option><option>Last 90 days</option></select>
              </CardHeader>
              <CardContent className="pt-5">
                <div className="flex items-end gap-3 sm:gap-5">
                  <div className="flex h-[210px] flex-col justify-between pb-5 text-[10px] text-muted-foreground"><span>10</span><span>8</span><span>6</span><span>4</span><span>2</span></div>
                  <div className="relative h-[210px] flex-1 pb-5">
                    <div className="absolute inset-x-0 top-0 border-t border-dashed border-border/70" /><div className="absolute inset-x-0 top-1/4 border-t border-dashed border-border/70" /><div className="absolute inset-x-0 top-1/2 border-t border-dashed border-border/70" /><div className="absolute inset-x-0 top-3/4 border-t border-dashed border-border/70" /><div className="absolute inset-x-0 bottom-5 border-t border-border" />
                    <svg viewBox="0 0 700 180" preserveAspectRatio="none" className="absolute inset-0 h-[180px] w-full overflow-visible" role="img" aria-label="Mood trend rises from 6.2 on Monday to 8.9 on Sunday"><defs><linearGradient id="mood-fill" x1="0" x2="0" y1="0" y2="1"><stop offset="0" stopColor="var(--chart-mood)" stopOpacity=".22" /><stop offset="1" stopColor="var(--chart-mood)" stopOpacity="0" /></linearGradient></defs><path d="M0 96 C70 78 70 78 116 70 S180 84 233 58 S300 70 350 53 S420 65 467 42 S535 55 583 26 S660 22 700 10 L700 180 L0 180 Z" fill="url(#mood-fill)" /><path d="M0 96 C70 78 70 78 116 70 S180 84 233 58 S300 70 350 53 S420 65 467 42 S535 55 583 26 S660 22 700 10" fill="none" stroke="var(--chart-mood)" strokeLinecap="round" strokeWidth="3" /><circle cx="700" cy="10" r="5" fill="var(--background)" stroke="var(--chart-mood)" strokeWidth="3" /></svg>
                    <div className="absolute inset-x-0 bottom-0 flex justify-between text-[10px] text-muted-foreground">{moodPoints.map((point) => <span key={point.day}>{point.day}</span>)}</div>
                  </div>
                </div>
                <div className="mt-4 flex items-center gap-2 text-xs text-primary"><TrendingUp className="h-3.5 w-3.5" /> Your mood is trending upward this week</div>
              </CardContent>
            </Card>

            <Card className="border-border/70 bg-primary text-primary-foreground shadow-card">
              <CardHeader className="pb-2"><div className="mb-3 flex h-10 w-10 items-center justify-center rounded-xl bg-primary-foreground/15"><Sparkles className="h-5 w-5" /></div><CardTitle className="text-base text-primary-foreground">A thought for you</CardTitle></CardHeader>
              <CardContent><p className="text-[22px] font-medium leading-8 tracking-tight">“Small steps still move you forward.”</p><div className="mt-8 border-t border-primary-foreground/15 pt-4"><p className="text-xs leading-5 text-primary-foreground/70">Based on your reflections this week, you’ve been showing up consistently — even on the slower days.</p><Button variant="ghost" className="mt-3 h-auto p-0 text-xs text-primary-foreground hover:bg-transparent hover:text-primary-foreground/80">View weekly reflection <ArrowUpRight className="h-3.5 w-3.5" /></Button></div></CardContent>
            </Card>
          </section>

          <section className="mt-6 grid gap-6 xl:grid-cols-[minmax(0,1.1fr)_minmax(0,0.9fr)]">
            <Card className="border-border/70 shadow-card">
              <CardHeader className="flex-row items-center justify-between space-y-0 pb-4"><div><CardTitle className="text-base">Recent journal entries</CardTitle><p className="mt-1 text-xs text-muted-foreground">Your latest moments of reflection</p></div><Button variant="ghost" size="sm" className="text-xs text-primary hover:text-primary" onClick={() => setActiveNav("Journal")}>View all <ArrowUpRight className="h-3.5 w-3.5" /></Button></CardHeader>
              <CardContent className="space-y-1 pt-0">
                {entries.length === 0 ? (
                  <p className="p-4 text-center text-sm text-muted-foreground">You don't have any journal entries yet. Click the <strong className="font-semibold text-foreground">Write</strong> button to start reflecting!</p>
                ) : (
                  entries.slice(0, 3).map((entry) => <JournalRow key={entry.id} entry={entry} />)
                )}
              </CardContent>
            </Card>

            <Card className="border-border/70 shadow-card">
              <CardHeader className="flex-row items-center justify-between space-y-0 pb-4"><div><CardTitle className="text-base">Goals in progress</CardTitle><p className="mt-1 text-xs text-muted-foreground">Keep the bigger picture in sight</p></div><Button variant="ghost" size="icon" aria-label="Add a goal"><Plus /></Button></CardHeader>
              <CardContent className="space-y-5 pt-0">{(backendGoals.length > 0 ? backendGoals.map((g: any) => ({ title: g.title, category: g.category || "OTHER", deadline: g.deadline || "TBD", progress: g.progress || 0, color: "sky" })) : goals).map((goal: any) => <GoalRow key={goal.title} goal={goal as any} />)}</CardContent>
            </Card>
          </section>

          <section className="mt-6 grid gap-6 lg:grid-cols-[minmax(0,1fr)_minmax(0,1fr)]">
            <Card className="border-border/70 shadow-card"><CardHeader className="flex-row items-center justify-between space-y-0 pb-4"><div><CardTitle className="text-base">Your habits</CardTitle><p className="mt-1 text-xs text-muted-foreground">Consistency is built one day at a time</p></div><Button variant="outline" size="sm" className="text-xs">See insights</Button></CardHeader><CardContent className="grid gap-3 sm:grid-cols-3 lg:grid-cols-1 xl:grid-cols-3">{(backendHabits.length > 0 ? backendHabits.map((h: any, i: number) => ({ name: h.habit, days: `${h.daysPerformed || 0} / ${h.totalOccurrences || 0} days`, value: h.consistency || 0, icon: i%2===0 ? Activity : HeartPulse, color: "mint" })) : habits).map((habit: any) => <HabitCard key={habit.name} habit={habit as any} />)}</CardContent></Card>
            <Card className="border-border/70 bg-secondary/35 shadow-card"><CardHeader className="pb-3"><div className="flex items-center gap-2"><div className="flex h-8 w-8 items-center justify-center rounded-lg bg-card text-primary shadow-sm"><CalendarDays className="h-4 w-4" /></div><CardTitle className="text-base">Your week at a glance</CardTitle></div></CardHeader><CardContent><div className="grid grid-cols-7 gap-2">{["M", "T", "W", "T", "F", "S", "S"].map((day, index) => <div key={`${day}-${index}`} className="text-center"><p className="mb-2 text-[10px] font-semibold text-muted-foreground">{day}</p><div className={`mx-auto flex h-9 w-9 items-center justify-center rounded-full text-xs font-semibold ${index < 6 ? "bg-primary text-primary-foreground" : "border border-primary/25 bg-card text-primary"}`}>{index < 6 ? <Check className="h-3.5 w-3.5" /> : "9"}</div></div>)}</div><div className="mt-6 flex items-start gap-3 rounded-xl border border-border/70 bg-card p-3"><div className="mt-0.5 flex h-7 w-7 shrink-0 items-center justify-center rounded-full bg-peach text-peach-foreground"><Flame className="h-3.5 w-3.5" /></div><div><p className="text-xs font-semibold">Six days in a row</p><p className="mt-1 text-[11px] leading-4 text-muted-foreground">You’re one reflection away from your next milestone.</p></div></div></CardContent></Card>
          </section>
        </div>
      </main>

      <nav className="fixed inset-x-0 bottom-0 z-20 grid grid-cols-5 border-t border-border bg-background/95 px-2 pb-[env(safe-area-inset-bottom)] pt-2 backdrop-blur-md lg:hidden" aria-label="Bottom navigation">{navItems.map((item) => { const Icon = item.icon; return <button key={item.label} onClick={() => setActiveNav(item.label)} className={`flex min-h-14 flex-col items-center gap-1 text-[10px] font-medium transition-colors ${activeNav === item.label ? "text-primary" : "text-muted-foreground"}`}><Icon className="h-5 w-5" /><span>{item.label}</span></button>; })}</nav>

      {isJournalOpen && <div className="fixed inset-0 z-50 flex items-end justify-center bg-foreground/25 p-0 sm:items-center sm:p-4" role="dialog" aria-modal="true" aria-labelledby="journal-title"><div className="w-full max-w-lg rounded-t-2xl border border-border bg-card p-6 shadow-xl sm:rounded-2xl"><div className="flex items-start justify-between"><div><p className="text-xs font-semibold uppercase tracking-[0.16em] text-primary">Daily reflection</p><h2 id="journal-title" className="mt-2 text-xl font-semibold">What’s on your mind?</h2></div><Button variant="ghost" size="icon" onClick={() => setIsJournalOpen(false)} aria-label="Close journal"><X /></Button></div><Textarea autoFocus value={journalText} onChange={(event) => setJournalText(event.target.value)} placeholder="Take a moment to write freely..." className="mt-6 min-h-[170px] resize-none border-border bg-background text-sm leading-6" /><div className="mt-4 flex items-center justify-between gap-3"><p className="text-xs text-muted-foreground">Your reflection will be gently analyzed.</p><Button onClick={handleSaveJournal} disabled={!journalText.trim()}><PenLine /> Save entry</Button></div></div></div>}
    </div>
  );
}

function Logo() { return <div className="flex items-center gap-2.5"><div className="flex h-9 w-9 items-center justify-center rounded-xl bg-primary text-primary-foreground"><Activity className="h-[18px] w-[18px]" /></div><span className="font-display text-lg font-bold tracking-tight">MindTrack</span></div>; }

function NavButton({ item, active, onClick }: { item: NavItem; active: boolean; onClick: () => void }) { const Icon = item.icon; return <button onClick={onClick} className={`group flex w-full items-center gap-3 rounded-xl px-3 py-2.5 text-left text-sm font-medium transition-colors ${active ? "bg-primary/10 text-primary" : "text-muted-foreground hover:bg-accent hover:text-foreground"}`}><Icon className="h-[17px] w-[17px]" /><span>{item.label}</span>{active && <span className="ml-auto h-1.5 w-1.5 rounded-full bg-primary" />}</button>; }

function StatCard({ label, value, note, icon: Icon, accent, trend }: { label: string; value: string; note: string; icon: typeof Flame; accent: string; trend: string }) { return <Card className="border-border/70 shadow-card"><CardContent className="p-5"><div className="flex items-start justify-between"><div className={`flex h-9 w-9 items-center justify-center rounded-xl bg-${accent}`}><Icon className={`h-4 w-4 text-${accent}-foreground`} /></div><Badge variant="outline" className="border-primary/15 bg-primary/5 text-[10px] font-medium text-primary">{trend}</Badge></div><p className="mt-5 text-xs font-medium text-muted-foreground">{label}</p><p className="mt-1 text-2xl font-semibold tracking-tight">{value}</p><p className="mt-1 text-[11px] text-muted-foreground">{note}</p></CardContent></Card>; }

function JournalRow({ entry }: { entry: (typeof initialEntries)[number] }) { const toneClass = `bg-${entry.tone}`; return <div className="group flex gap-3 rounded-xl p-3 transition-colors hover:bg-secondary/45"><div className={`mt-0.5 flex h-9 w-9 shrink-0 items-center justify-center rounded-xl ${toneClass}`}><PenLine className={`h-4 w-4 text-${entry.tone}-foreground`} /></div><div className="min-w-0 flex-1"><div className="flex flex-wrap items-center justify-between gap-2"><p className="text-xs font-semibold">{entry.date}</p><AnalysisBadge status={entry.status} /></div><p className="mt-1.5 line-clamp-2 text-xs leading-5 text-muted-foreground">{entry.content}</p><div className="mt-2 flex items-center gap-2 text-[11px] text-muted-foreground">{entry.score > 0 && <><span className="font-medium text-foreground">{entry.emotion}</span><span className="text-border">•</span><span>Mood {entry.score}/10</span></>}</div></div><Button variant="ghost" size="icon" className="mt-1 shrink-0 opacity-0 transition-opacity group-hover:opacity-100" aria-label="More entry actions"><MoreHorizontal /></Button></div>; }

function AnalysisBadge({ status }: { status: string }) { const label = status.charAt(0) + status.slice(1).toLowerCase(); return <span className={`inline-flex items-center gap-1.5 text-[10px] font-medium ${status === "COMPLETED" ? "text-primary" : status === "PROCESSING" ? "text-muted-foreground" : status === "PENDING" ? "text-sky-foreground" : "text-destructive"}`}>{status === "COMPLETED" ? <Check className="h-3 w-3" /> : <Clock3 className="h-3 w-3" />}{label}</span>; }

function GoalRow({ goal }: { goal: (typeof goals)[number] }) { return <div><div className="mb-2 flex items-start justify-between gap-3"><div className="flex items-start gap-2.5"><div className={`mt-0.5 h-2 w-2 rounded-full bg-${goal.color}`} /><div><p className="text-xs font-semibold">{goal.title}</p><p className="mt-1 text-[10px] text-muted-foreground">{goal.category.charAt(0) + goal.category.slice(1).toLowerCase()} <span className="mx-1">•</span> Due {goal.deadline}</p></div></div><span className="text-xs font-semibold text-foreground">{goal.progress}%</span></div><Progress value={goal.progress} className="h-1.5 bg-secondary" /></div>; }

function HabitCard({ habit }: { habit: (typeof habits)[number] }) { const Icon = habit.icon; return <div className="rounded-xl border border-border/70 bg-background p-3"><div className={`mb-3 flex h-8 w-8 items-center justify-center rounded-lg bg-${habit.color}`}><Icon className={`h-3.5 w-3.5 text-${habit.color}-foreground`} /></div><p className="text-xs font-semibold">{habit.name}</p><p className="mt-1 text-[10px] text-muted-foreground">{habit.days}</p><div className="mt-3 flex items-center gap-2"><Progress value={habit.value} className="h-1 flex-1 bg-secondary" /><span className="text-[10px] font-medium text-muted-foreground">{habit.value}%</span></div></div>; }
