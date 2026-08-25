export interface WebPythonProject {
  id: string;
  name: string;
  template: 'empty' | 'flask' | 'fastapi' | 'telegram' | 'automation';
  entryPoint: string;
  pythonVersion: 'Python 3.11' | 'Python 3.12' | 'Python 3.13';
  files: Record<string, string>;
  dependencies: string[];
  status: 'IDLE' | 'RUNNING' | 'STOPPED' | 'FAILED';
  lastRunTime?: number;
  serverPort?: number;
  gitBranch: string;
  gitCommits: { message: string; timestamp: number; author: string }[];
  envVars: Record<string, string>;
}

export interface ProcessMetricState {
  projectId: string;
  projectName: string;
  cpu: number;
  ramMb: number;
  uptimeSeconds: number;
  serverUrl?: string;
  lanUrl?: string;
}

export interface TerminalLog {
  id: string;
  text: string;
  type: 'stdout' | 'stderr' | 'system' | 'git' | 'pip';
  timestamp: number;
}
