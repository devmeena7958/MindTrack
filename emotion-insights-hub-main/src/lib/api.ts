const API_BASE_URL = typeof window !== "undefined" && window.location.hostname === "localhost"
  ? "http://localhost:8082"
  : "http://localhost:8082";

const TOKEN_KEY = "mindtrack_jwt_token";

export function getToken(): string | null {
  if (typeof window === "undefined") return null;
  return localStorage.getItem(TOKEN_KEY);
}

export function setToken(token: string): void {
  if (typeof window === "undefined") return;
  localStorage.setItem(TOKEN_KEY, token);
}

export function removeToken(): void {
  if (typeof window === "undefined") return;
  localStorage.removeItem(TOKEN_KEY);
}

export interface UserRequest {
  userName: string;
  password?: string;
}

export interface GoalExtraction {
  title: string;
  category?: string;
  targetDate?: string;
}

export interface AiAnalysisResponse {
  primaryEmotion?: string;
  sentimentScore?: number;
  energyLevel?: number;
  summary?: string;
  positiveAspects?: string;
  areasOfConcern?: string;
  suggestion?: string;
  activities?: string[];
  goals?: GoalExtraction[];
}

export interface JournalEntryResponse {
  id: string;
  content: string;
  createdAt: string;
  updatedAt: string;
  user?: { userName: string };
  analysisStatus: "PENDING" | "PROCESSING" | "COMPLETED" | "FAILED";
  aiResponse?: AiAnalysisResponse;
}

export interface AnalyticsOverviewResponse {
  totalEntries: number;
  averageSentiment?: number;
  averageEnergy?: number;
  mostCommonEmotion?: string;
  currentStreak: number;
}

export interface EmotionTimeline {
  date: string;
  emotion: string;
  sentimentScore: number;
}

export interface HabitResponse {
  habit: string;
  totalOccurrences: number;
  daysPerformed: number;
  consistency: number;
  currentStreak: number;
}

export interface GoalResponse {
  id: string;
  title: string;
  category: "HEALTH" | "CAREER" | "PERSONAL" | "FINANCE" | "RELATIONSHIPS" | "OTHER";
  deadline?: string;
  status?: "NOT_STARTED" | "IN_PROGRESS" | "COMPLETED" | "CANCELLED";
  progress?: number;
}

async function request<T>(endpoint: string, options: RequestInit = {}): Promise<T> {
  const token = getToken();
  const headers: Record<string, string> = {
    "Content-Type": "application/json",
    ...(options.headers as Record<string, string>),
  };

  if (token) {
    headers["Authorization"] = `Bearer ${token}`;
  }

  const response = await fetch(`${API_BASE_URL}${endpoint}`, {
    ...options,
    headers,
  });

  if (!response.ok) {
    const errorText = await response.text();
    throw new Error(errorText || `API error ${response.status}: ${response.statusText}`);
  }

  const contentType = response.headers.get("content-type");
  if (contentType && contentType.includes("application/json")) {
    return response.json() as Promise<T>;
  }

  return (await response.text()) as unknown as T;
}

export async function loginUser(credentials: UserRequest): Promise<string> {
  const token = await request<string>("/user/login", {
    method: "POST",
    body: JSON.stringify(credentials),
  });
  setToken(token);
  return token;
}

export async function registerUser(credentials: UserRequest): Promise<string> {
  return request<string>("/user", {
    method: "POST",
    body: JSON.stringify(credentials),
  });
}

export async function getJournalEntries(): Promise<JournalEntryResponse[]> {
  return request<JournalEntryResponse[]>("/journal-entries", { method: "GET" });
}

export async function createJournalEntry(content: string): Promise<JournalEntryResponse> {
  return request<JournalEntryResponse>("/journal-entries", {
    method: "POST",
    body: JSON.stringify({ content }),
  });
}

export async function deleteJournalEntry(id: string): Promise<void> {
  return request<void>(`/journal-entries/${id}`, { method: "DELETE" });
}

export async function getAnalyticsOverview(): Promise<AnalyticsOverviewResponse> {
  return request<AnalyticsOverviewResponse>("/analytics/overview", { method: "GET" });
}

export async function getEmotionTimeline(): Promise<EmotionTimeline[]> {
  return request<EmotionTimeline[]>("/analytics/emotions", { method: "GET" });
}

export async function getHabits(): Promise<HabitResponse[]> {
  return request<HabitResponse[]>("/habits", { method: "GET" });
}

export async function getGoals(): Promise<GoalResponse[]> {
  return request<GoalResponse[]>("/goals", { method: "GET" });
}

export async function getWeeklyCoachAnalysis(): Promise<string> {
  return request<string>("/weekly-coach/analysis", { method: "GET" });
}
