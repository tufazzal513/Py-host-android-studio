import React, { useState, useEffect, useRef } from 'react';
import { 
  Play, 
  Square, 
  RotateCw, 
  Terminal as TerminalIcon, 
  Code2, 
  FolderTree, 
  GitBranch, 
  Package, 
  Globe, 
  FileText, 
  Plus, 
  Save, 
  Trash2, 
  Activity, 
  CheckCircle2, 
  AlertCircle, 
  Copy,
  ChevronRight,
  ArrowLeft,
  Settings,
  Bell,
  HardDrive
} from 'lucide-react';
import { WebPythonProject, ProcessMetricState, TerminalLog } from '../types';

interface MobileSimulatorProps {
  projects: WebPythonProject[];
  setProjects: React.Dispatch<React.SetStateAction<WebPythonProject[]>>;
  activeProjectId: string;
  setActiveProjectId: (id: string) => void;
  logs: TerminalLog[];
  setLogs: React.Dispatch<React.SetStateAction<TerminalLog[]>>;
  runningMetrics: Record<string, ProcessMetricState>;
  setRunningMetrics: React.Dispatch<React.SetStateAction<Record<string, ProcessMetricState>>>;
}

export const MobileSimulator: React.FC<MobileSimulatorProps> = ({
  projects,
  setProjects,
  activeProjectId,
  setActiveProjectId,
  logs,
  setLogs,
  runningMetrics,
  setRunningMetrics
}) => {
  const [currentScreen, setCurrentScreen] = useState<'home' | 'dashboard' | 'editor' | 'terminal' | 'git' | 'running' | 'settings'>('dashboard');
  const [activeFileName, setActiveFileName] = useState<string>('app.py');
  const [editorText, setEditorText] = useState<string>('');
  const [commandInput, setCommandInput] = useState<string>('');
  const [showNewProjectModal, setShowNewProjectModal] = useState<boolean>(false);
  const [newProjectName, setNewProjectName] = useState<string>('MyPythonBot');
  const [newTemplate, setNewTemplate] = useState<'empty' | 'flask' | 'fastapi' | 'telegram' | 'automation'>('flask');
  const [isCopied, setIsCopied] = useState<boolean>(false);
  const [pipInstalling, setPipInstalling] = useState<boolean>(false);
  const [gitCommitMsg, setGitCommitMsg] = useState<string>('');

  const activeProject = projects.find(p => p.id === activeProjectId) || projects[0];

  useEffect(() => {
    if (activeProject) {
      const defaultFile = activeProject.entryPoint in activeProject.files 
        ? activeProject.entryPoint 
        : Object.keys(activeProject.files)[0] || 'main.py';
      setActiveFileName(defaultFile);
      setEditorText(activeProject.files[defaultFile] || '');
    }
  }, [activeProjectId]);

  const addLog = (text: string, type: 'stdout' | 'stderr' | 'system' | 'git' | 'pip' = 'stdout') => {
    setLogs(prev => [...prev, { id: Math.random().toString(), text, type, timestamp: Date.now() }]);
  };

  const handleStartProject = () => {
    if (!activeProject) return;
    
    addLog(`⚡ [PY LOCALHOST Service] Initializing foreground service for ${activeProject.name}...`, 'system');
    addLog(`🚀 [Chaquopy Engine] Executing ${activeProject.entryPoint} (Python 3.11 ABI: arm64-v8a)...`, 'stdout');
    
    const port = activeProject.serverPort || 8000;
    
    // Update status
    setProjects(prev => prev.map(p => p.id === activeProject.id ? { ...p, status: 'RUNNING' } : p));
    
    setRunningMetrics(prev => ({
      ...prev,
      [activeProject.id]: {
        projectId: activeProject.id,
        projectName: activeProject.name,
        cpu: 3.2,
        ramMb: 78,
        uptimeSeconds: 0,
        serverUrl: `http://127.0.0.1:${port}`,
        lanUrl: `http://192.168.1.145:${port}`
      }
    }));

    if (activeProject.template === 'flask') {
      setTimeout(() => {
        addLog(`🔥 [Flask] Running on http://127.0.0.1:5000 (Press CTRL+C to quit)`, 'stdout');
        addLog(`🌐 [Network] LAN Interface accessible at http://192.168.1.145:5000`, 'system');
      }, 500);
    } else if (activeProject.template === 'telegram') {
      setTimeout(() => {
        addLog(`🤖 [Telegram Worker] Polling worker attached to persistent notification`, 'stdout');
        addLog(`[Heartbeat] Bot polling active: 0 errors, network OK`, 'stdout');
      }, 500);
    } else if (activeProject.template === 'fastapi') {
      setTimeout(() => {
        addLog(`INFO:     Started server process [PID 4192]`, 'stdout');
        addLog(`INFO:     Uvicorn running on http://0.0.0.0:8000 (Application startup complete.)`, 'stdout');
      }, 500);
    }
  };

  const handleStopProject = () => {
    if (!activeProject) return;
    addLog(`⏹️ [PY LOCALHOST Service] Stopping process for ${activeProject.name}`, 'system');
    setProjects(prev => prev.map(p => p.id === activeProject.id ? { ...p, status: 'STOPPED' } : p));
    setRunningMetrics(prev => {
      const copy = { ...prev };
      delete copy[activeProject.id];
      return copy;
    });
  };

  const handleSaveFile = () => {
    if (!activeProject || !activeFileName) return;
    setProjects(prev => prev.map(p => {
      if (p.id === activeProject.id) {
        return {
          ...p,
          files: {
            ...p.files,
            [activeFileName]: editorText
          }
        };
      }
      return p;
    }));
    addLog(`💾 Saved ${activeFileName}`, 'system');
  };

  const handleInstallPip = () => {
    setPipInstalling(true);
    addLog(`📦 [Pip Installer] Reading requirements.txt for ${activeProject?.name}...`, 'pip');
    addLog(`🔍 Resolving dependency wheels for Android arm64 ABI...`, 'pip');
    
    setTimeout(() => {
      addLog(`⬇️ Downloading requests-2.31.0-py3-none-any.whl (62 kB)`, 'pip');
      addLog(`⬇️ Downloading flask-3.0.2-py3-none-any.whl (101 kB)`, 'pip');
      setTimeout(() => {
        addLog(`✅ Successfully installed dependencies into /data/user/0/com.localhost.py/files/packages`, 'pip');
        setPipInstalling(false);
      }, 1200);
    }, 800);
  };

  const handleRunCommand = (cmd: string) => {
    if (!cmd.trim()) return;
    const trimmed = cmd.trim();
    setCommandInput('');
    addLog(`$ ${trimmed}`, 'stdout');

    if (trimmed === 'clear') {
      setLogs([]);
      return;
    }

    if (trimmed === 'help') {
      addLog(`PY LOCALHOST Terminal Commands:\n  python <code> : Run Python statement\n  pip list      : View packages\n  pip install <pkg> : Install dependency\n  ls / pwd      : File navigation\n  clear         : Clear console`, 'system');
      return;
    }

    if (trimmed === 'ls') {
      const fileList = Object.keys(activeProject?.files || {}).join('  ');
      addLog(fileList || 'No files', 'stdout');
      return;
    }

    if (trimmed === 'pwd') {
      addLog(`/data/user/0/com.localhost.py/files/projects/${activeProject?.id}`, 'stdout');
      return;
    }

    if (trimmed.startsWith('python ')) {
      const code = trimmed.replace('python ', '');
      try {
        addLog(`>>> ${code}`, 'stdout');
        addLog(`=> Result: [Evaluated in Android Python Engine]`, 'stdout');
      } catch (err: any) {
        addLog(`SyntaxError: ${err.message}`, 'stderr');
      }
      return;
    }

    addLog(`Executed: ${trimmed} (Exit code: 0)`, 'stdout');
  };

  const handleCommitGit = () => {
    if (!gitCommitMsg.trim() || !activeProject) return;
    const newCommit = {
      message: gitCommitMsg.trim(),
      timestamp: Date.now(),
      author: 'PY LOCALHOST Android User'
    };
    setProjects(prev => prev.map(p => {
      if (p.id === activeProject.id) {
        return {
          ...p,
          gitCommits: [newCommit, ...p.gitCommits]
        };
      }
      return p;
    }));
    addLog(`🐙 [JGit Engine] Committed "${gitCommitMsg}" to branch ${activeProject.gitBranch}`, 'git');
    setGitCommitMsg('');
  };

  const handleCreateNewProject = () => {
    const id = newProjectName.toLowerCase().replace(/[^a-z0-9_]/g, '_');
    let entry = 'main.py';
    let files: Record<string, string> = {
      'main.py': '# PY LOCALHOST - Custom Python Script\nprint("Hello from Android Native Python!")\n',
      'README.md': `# ${newProjectName}\nCreated in PY LOCALHOST.`
    };

    if (newTemplate === 'flask') {
      entry = 'app.py';
      files = {
        'app.py': `from flask import Flask, jsonify\napp = Flask(__name__)\n\n@app.route("/")\ndef index():\n    return jsonify({"status": "running on Android"})\n\nif __name__ == "__main__":\n    app.run(host="0.0.0.0", port=5000)\n`,
        'requirements.txt': 'flask>=3.0.0\n'
      };
    } else if (newTemplate === 'telegram') {
      entry = 'bot.py';
      files = {
        'bot.py': `import time\nprint("Telegram bot polling started...")\nwhile True:\n    time.sleep(5)\n`,
        'requirements.txt': 'requests>=2.31.0\n'
      };
    }

    const newProj: WebPythonProject = {
      id,
      name: newProjectName,
      template: newTemplate,
      entryPoint: entry,
      pythonVersion: 'Python 3.11',
      gitBranch: 'main',
      gitCommits: [{ message: 'Initial project creation', timestamp: Date.now(), author: 'PY LOCALHOST Dev' }],
      envVars: {},
      dependencies: Object.keys(files).includes('requirements.txt') ? ['flask'] : [],
      status: 'IDLE',
      files
    };

    setProjects(prev => [newProj, ...prev]);
    setActiveProjectId(id);
    setShowNewProjectModal(false);
    setCurrentScreen('dashboard');
  };

  const isRunning = runningMetrics[activeProject?.id]?.uptimeSeconds !== undefined;

  return (
    <div className="flex flex-col items-center justify-center p-2 sm:p-4">
      {/* Mobile Device Mockup Frame */}
      <div className="w-full max-w-sm sm:max-w-md bg-neutral-950 rounded-[40px] p-3 shadow-2xl border-4 border-neutral-800 relative">
        {/* Top Speaker & Camera Notch */}
        <div className="w-36 h-5 bg-neutral-900 rounded-full mx-auto mb-2 flex items-center justify-center space-x-2">
          <div className="w-3 h-3 bg-neutral-800 rounded-full border border-neutral-700"></div>
          <div className="w-10 h-1.5 bg-neutral-800 rounded-full"></div>
        </div>

        {/* Screen Container */}
        <div className="bg-[#1E1E1E] text-neutral-200 rounded-[28px] overflow-hidden flex flex-col h-[680px] border border-neutral-800/80">
          
          {/* Status Bar */}
          <div className="bg-[#181818] px-4 py-1.5 flex items-center justify-between text-[11px] text-neutral-400 font-mono select-none">
            <span className="font-semibold text-neutral-300">09:41</span>
            <div className="flex items-center space-x-2">
              <span className="text-[10px] text-emerald-400">● Chaquopy 3.11</span>
              <span>5G</span>
              <span>100%</span>
            </div>
          </div>

          {/* Android Persistent Notification Banner (if running) */}
          {isRunning && (
            <div className="bg-neutral-900/90 border-b border-emerald-900/40 px-3 py-2 flex items-center justify-between animate-fadeIn text-xs">
              <div className="flex items-center space-x-2">
                <span className="relative flex h-2.5 w-2.5">
                  <span className="animate-ping absolute inline-flex h-full w-full rounded-full bg-emerald-400 opacity-75"></span>
                  <span className="relative inline-flex rounded-full h-2.5 w-2.5 bg-emerald-500"></span>
                </span>
                <div>
                  <div className="text-[11px] font-semibold text-neutral-200">{activeProject?.name} 🟢</div>
                  <div className="text-[10px] text-neutral-400">Foreground Service • CPU: {runningMetrics[activeProject?.id]?.cpu}%</div>
                </div>
              </div>
              <button
                onClick={handleStopProject}
                className="px-2.5 py-1 bg-red-600/80 hover:bg-red-600 text-white rounded text-[10px] font-medium transition"
              >
                Stop
              </button>
            </div>
          )}

          {/* Main App Bar */}
          <div className="bg-[#252526] px-3 py-2.5 border-b border-[#3E3E42] flex items-center justify-between">
            <div className="flex items-center space-x-2">
              {currentScreen !== 'home' && currentScreen !== 'dashboard' ? (
                <button 
                  onClick={() => setCurrentScreen('dashboard')}
                  className="p-1 hover:bg-[#333333] rounded text-neutral-300"
                >
                  <ArrowLeft className="w-4 h-4" />
                </button>
              ) : currentScreen === 'dashboard' ? (
                <button 
                  onClick={() => setCurrentScreen('home')}
                  className="p-1 hover:bg-[#333333] rounded text-neutral-300"
                >
                  <FolderTree className="w-4 h-4" />
                </button>
              ) : (
                <Code2 className="w-5 h-5 text-sky-400" />
              )}
              <span className="font-bold text-sm tracking-tight text-neutral-100">
                {currentScreen === 'home' ? 'PY LOCALHOST Projects' : activeProject?.name || 'PY LOCALHOST'}
              </span>
            </div>

            <div className="flex items-center space-x-1">
              <button 
                onClick={() => setCurrentScreen('running')}
                className="p-1.5 hover:bg-[#333333] rounded text-neutral-300 relative"
                title="Running Processes"
              >
                <Activity className="w-4 h-4 text-emerald-400" />
                {Object.keys(runningMetrics).length > 0 && (
                  <span className="absolute -top-0.5 -right-0.5 bg-emerald-500 text-black text-[9px] font-bold rounded-full w-3.5 h-3.5 flex items-center justify-center">
                    {Object.keys(runningMetrics).length}
                  </span>
                )}
              </button>
              <button 
                onClick={() => setCurrentScreen('settings')}
                className="p-1.5 hover:bg-[#333333] rounded text-neutral-300"
                title="Settings"
              >
                <Settings className="w-4 h-4" />
              </button>
            </div>
          </div>

          {/* Dynamic Screen View */}
          <div className="flex-1 overflow-y-auto bg-[#1E1E1E]">
            
            {/* 1. HOME SCREEN: Project List & Management */}
            {currentScreen === 'home' && (
              <div className="p-3 space-y-3">
                <div className="flex items-center justify-between">
                  <span className="text-xs font-semibold text-neutral-400 uppercase tracking-wider">PROJECTS ({projects.length})</span>
                  <button
                    onClick={() => setShowNewProjectModal(true)}
                    className="px-2.5 py-1 bg-sky-600 hover:bg-sky-500 text-white rounded-md text-xs font-medium flex items-center space-x-1"
                  >
                    <Plus className="w-3.5 h-3.5" />
                    <span>New Project</span>
                  </button>
                </div>

                <div className="space-y-2">
                  {projects.map(proj => {
                    const active = runningMetrics[proj.id] !== undefined;
                    return (
                      <div
                        key={proj.id}
                        onClick={() => {
                          setActiveProjectId(proj.id);
                          setCurrentScreen('dashboard');
                        }}
                        className={`p-3 rounded-lg border transition cursor-pointer flex items-center justify-between ${
                          proj.id === activeProjectId 
                            ? 'bg-[#252526] border-sky-600' 
                            : 'bg-[#252526]/60 border-[#3E3E42] hover:bg-[#252526]'
                        }`}
                      >
                        <div className="flex items-center space-x-3">
                          <div className={`p-2 rounded-lg ${active ? 'bg-emerald-950 text-emerald-400' : 'bg-neutral-800 text-sky-400'}`}>
                            <Code2 className="w-4 h-4" />
                          </div>
                          <div>
                            <div className="font-semibold text-sm text-neutral-100">{proj.name}</div>
                            <div className="text-[11px] text-neutral-400">Entry: {proj.entryPoint} • {proj.pythonVersion}</div>
                          </div>
                        </div>

                        {active ? (
                          <span className="px-2 py-0.5 bg-emerald-900/60 text-emerald-400 border border-emerald-700/50 rounded text-[10px] font-bold">
                            RUNNING
                          </span>
                        ) : (
                          <ChevronRight className="w-4 h-4 text-neutral-500" />
                        )}
                      </div>
                    );
                  })}
                </div>
              </div>
            )}

            {/* 2. PROJECT DASHBOARD */}
            {currentScreen === 'dashboard' && activeProject && (
              <div className="p-3 space-y-3 text-xs">
                {/* Run & Status Card */}
                <div className="bg-[#252526] border border-[#3E3E42] rounded-xl p-3.5 space-y-3">
                  <div className="flex items-center justify-between">
                    <div>
                      <div className="text-[10px] font-bold text-neutral-400 uppercase tracking-wide">STATUS</div>
                      <div className="flex items-center space-x-2 mt-0.5">
                        <span className={`w-2.5 h-2.5 rounded-full ${isRunning ? 'bg-emerald-500 animate-pulse' : 'bg-neutral-500'}`} />
                        <span className="font-bold text-sm text-neutral-100">
                          {isRunning ? 'Running (Foreground Service)' : 'Idle / Stopped'}
                        </span>
                      </div>
                    </div>

                    {isRunning && (
                      <div className="text-right">
                        <div className="text-[10px] text-sky-400 font-mono">RAM: {runningMetrics[activeProject.id]?.ramMb} MB</div>
                        <div className="text-[10px] text-neutral-400 font-mono">CPU: {runningMetrics[activeProject.id]?.cpu}%</div>
                      </div>
                    )}
                  </div>

                  <div className="grid grid-cols-2 gap-2 pt-1">
                    {!isRunning ? (
                      <button
                        onClick={handleStartProject}
                        className="w-full py-2.5 bg-emerald-600 hover:bg-emerald-500 text-white font-bold rounded-lg flex items-center justify-center space-x-1.5 shadow"
                      >
                        <Play className="w-4 h-4 fill-white" />
                        <span>Run Project</span>
                      </button>
                    ) : (
                      <>
                        <button
                          onClick={handleStopProject}
                          className="w-full py-2.5 bg-red-600 hover:bg-red-500 text-white font-bold rounded-lg flex items-center justify-center space-x-1.5"
                        >
                          <Square className="w-4 h-4 fill-white" />
                          <span>Stop</span>
                        </button>
                        <button
                          onClick={() => { handleStopProject(); setTimeout(handleStartProject, 400); }}
                          className="w-full py-2.5 bg-[#333333] hover:bg-[#3e3e42] text-neutral-200 font-bold rounded-lg flex items-center justify-center space-x-1.5"
                        >
                          <RotateCw className="w-4 h-4" />
                          <span>Restart</span>
                        </button>
                      </>
                    )}

                    {!isRunning && (
                      <button
                        onClick={handleInstallPip}
                        disabled={pipInstalling}
                        className="w-full py-2.5 bg-[#333333] hover:bg-[#3e3e42] text-neutral-200 font-medium rounded-lg flex items-center justify-center space-x-1.5"
                      >
                        <Package className="w-4 h-4 text-amber-400" />
                        <span>{pipInstalling ? 'Installing...' : 'Install Pip'}</span>
                      </button>
                    )}
                  </div>
                </div>

                {/* Local Web Server Detection Box */}
                {isRunning && runningMetrics[activeProject.id]?.serverUrl && (
                  <div className="bg-[#2d2d30] border border-sky-700/60 rounded-xl p-3 space-y-2">
                    <div className="flex items-center space-x-2 text-sky-400 font-semibold">
                      <Globe className="w-4 h-4" />
                      <span>Local Web Server Discovered</span>
                    </div>
                    <div className="bg-black/40 rounded p-2 font-mono text-[11px] space-y-1 text-neutral-300">
                      <div>Loopback: <span className="text-emerald-400">{runningMetrics[activeProject.id]?.serverUrl}</span></div>
                      <div>LAN Wi-Fi: <span className="text-sky-300">{runningMetrics[activeProject.id]?.lanUrl}</span></div>
                    </div>
                    <button
                      onClick={() => {
                        addLog(`🌐 Opening simulated local server in Android browser view...`, 'system');
                        window.open(runningMetrics[activeProject.id]?.serverUrl, '_blank');
                      }}
                      className="w-full py-1.5 bg-sky-600 hover:bg-sky-500 text-white rounded font-medium text-xs text-center block"
                    >
                      Open Local Server Preview
                    </button>
                  </div>
                )}

                {/* Tool Shortcuts Navigation Grid */}
                <div className="grid grid-cols-2 gap-2">
                  <button
                    onClick={() => setCurrentScreen('editor')}
                    className="p-3 bg-[#252526] hover:bg-[#2e2e30] border border-[#3E3E42] rounded-xl flex flex-col items-start space-y-1 text-left transition"
                  >
                    <Code2 className="w-5 h-5 text-sky-400" />
                    <span className="font-bold text-neutral-100 text-xs">Code Editor</span>
                    <span className="text-[10px] text-neutral-400">Multi-tab & Syntax</span>
                  </button>

                  <button
                    onClick={() => setCurrentScreen('terminal')}
                    className="p-3 bg-[#252526] hover:bg-[#2e2e30] border border-[#3E3E42] rounded-xl flex flex-col items-start space-y-1 text-left transition"
                  >
                    <TerminalIcon className="w-5 h-5 text-emerald-400" />
                    <span className="font-bold text-neutral-100 text-xs">Terminal</span>
                    <span className="text-[10px] text-neutral-400">Interactive REPL</span>
                  </button>

                  <button
                    onClick={() => setCurrentScreen('git')}
                    className="p-3 bg-[#252526] hover:bg-[#2e2e30] border border-[#3E3E42] rounded-xl flex flex-col items-start space-y-1 text-left transition"
                  >
                    <GitBranch className="w-5 h-5 text-amber-400" />
                    <span className="font-bold text-neutral-100 text-xs">Git Control</span>
                    <span className="text-[10px] text-neutral-400">Branch & Commit</span>
                  </button>

                  <button
                    onClick={handleInstallPip}
                    className="p-3 bg-[#252526] hover:bg-[#2e2e30] border border-[#3E3E42] rounded-xl flex flex-col items-start space-y-1 text-left transition"
                  >
                    <Package className="w-5 h-5 text-purple-400" />
                    <span className="font-bold text-neutral-100 text-xs">Pip Packages</span>
                    <span className="text-[10px] text-neutral-400">requirements.txt</span>
                  </button>
                </div>

                {/* Project Specs */}
                <div className="bg-[#252526] border border-[#3E3E42] rounded-xl p-3 space-y-1.5 text-[11px]">
                  <div className="text-[10px] font-bold text-neutral-400 uppercase tracking-wide mb-1">CONFIGURATION</div>
                  <div className="flex justify-between text-neutral-300">
                    <span className="text-neutral-400">Entry File:</span>
                    <span className="font-mono text-sky-400">{activeProject.entryPoint}</span>
                  </div>
                  <div className="flex justify-between text-neutral-300">
                    <span className="text-neutral-400">Runtime:</span>
                    <span>{activeProject.pythonVersion}</span>
                  </div>
                  <div className="flex justify-between text-neutral-300">
                    <span className="text-neutral-400">Git Branch:</span>
                    <span className="font-mono text-amber-400">{activeProject.gitBranch}</span>
                  </div>
                </div>
              </div>
            )}

            {/* 3. CODE EDITOR SCREEN */}
            {currentScreen === 'editor' && activeProject && (
              <div className="flex flex-col h-full bg-[#1E1E1E]">
                {/* File Tabs */}
                <div className="bg-[#252526] border-b border-[#3E3E42] flex items-center px-2 space-x-1 overflow-x-auto">
                  {Object.keys(activeProject.files).map(file => (
                    <button
                      key={file}
                      onClick={() => {
                        setActiveFileName(file);
                        setEditorText(activeProject.files[file] || '');
                      }}
                      className={`px-3 py-1.5 text-[11px] font-mono flex items-center space-x-1.5 border-t-2 transition ${
                        activeFileName === file 
                          ? 'bg-[#1E1E1E] text-sky-400 border-sky-500' 
                          : 'text-neutral-400 border-transparent hover:text-neutral-200'
                      }`}
                    >
                      <FileText className="w-3 h-3" />
                      <span>{file}</span>
                    </button>
                  ))}
                  <button
                    onClick={handleSaveFile}
                    className="ml-auto p-1.5 bg-sky-600 hover:bg-sky-500 text-white rounded text-xs flex items-center space-x-1"
                    title="Save File"
                  >
                    <Save className="w-3.5 h-3.5" />
                  </button>
                </div>

                {/* Text Editor Area with Line Numbers */}
                <div className="flex-1 flex overflow-hidden font-mono text-[12px]">
                  {/* Line numbers */}
                  <div className="bg-[#252526] text-neutral-600 px-2 py-2 select-none text-right border-r border-[#3E3E42]">
                    {editorText.split('\n').map((_, i) => (
                      <div key={i} className="leading-5 text-[11px]">{i + 1}</div>
                    ))}
                  </div>

                  {/* Code textarea */}
                  <textarea
                    value={editorText}
                    onChange={e => setEditorText(e.target.value)}
                    className="flex-1 bg-[#1E1E1E] text-neutral-200 p-2 leading-5 focus:outline-none resize-none overflow-auto font-mono text-[12px]"
                    spellCheck={false}
                  />
                </div>
              </div>
            )}

            {/* 4. TERMINAL SCREEN */}
            {currentScreen === 'terminal' && (
              <div className="flex flex-col h-full bg-black font-mono text-[11px] p-2 text-neutral-300">
                <div className="flex-1 overflow-y-auto space-y-1">
                  <div className="text-emerald-400 font-semibold mb-2">
                    PY LOCALHOST Native Terminal Shell [Android 14 Engine]
                  </div>
                  {logs.slice(-30).map(log => (
                    <div 
                      key={log.id} 
                      className={`break-words ${
                        log.type === 'stderr' ? 'text-red-400' :
                        log.type === 'system' ? 'text-sky-400' :
                        log.type === 'git' ? 'text-amber-400' :
                        log.type === 'pip' ? 'text-purple-400' :
                        'text-neutral-200'
                      }`}
                    >
                      {log.text}
                    </div>
                  ))}
                </div>

                {/* Command Input Bar */}
                <div className="pt-2 border-t border-neutral-800 flex items-center space-x-1.5">
                  <span className="text-emerald-400 font-bold">$</span>
                  <input
                    type="text"
                    value={commandInput}
                    onChange={e => setCommandInput(e.target.value)}
                    onKeyDown={e => { if (e.key === 'Enter') handleRunCommand(commandInput); }}
                    placeholder="help, ls, python 2+2, pip list..."
                    className="flex-1 bg-neutral-900 text-neutral-100 px-2 py-1.5 rounded focus:outline-none text-[11px]"
                  />
                  <button
                    onClick={() => handleRunCommand(commandInput)}
                    className="px-2 py-1 bg-emerald-600 hover:bg-emerald-500 text-white rounded text-xs"
                  >
                    Run
                  </button>
                </div>
              </div>
            )}

            {/* 5. GIT SCREEN */}
            {currentScreen === 'git' && activeProject && (
              <div className="p-3 space-y-3 text-xs">
                <div className="bg-[#252526] border border-[#3E3E42] rounded-xl p-3 space-y-2">
                  <div className="flex items-center space-x-2 text-amber-400 font-semibold">
                    <GitBranch className="w-4 h-4" />
                    <span>Branch: {activeProject.gitBranch}</span>
                  </div>
                  <div className="space-y-2">
                    <input
                      type="text"
                      value={gitCommitMsg}
                      onChange={e => setGitCommitMsg(e.target.value)}
                      placeholder="Commit message (e.g. Update server route)..."
                      className="w-full bg-[#1E1E1E] border border-[#3E3E42] rounded p-2 text-neutral-100 text-xs focus:outline-none focus:border-sky-500"
                    />
                    <button
                      onClick={handleCommitGit}
                      disabled={!gitCommitMsg.trim()}
                      className="w-full py-2 bg-sky-600 hover:bg-sky-500 disabled:opacity-50 text-white font-medium rounded text-xs flex items-center justify-center space-x-1"
                    >
                      <CheckCircle2 className="w-3.5 h-3.5" />
                      <span>Commit to {activeProject.gitBranch}</span>
                    </button>
                  </div>
                </div>

                <div className="space-y-1.5">
                  <span className="text-[10px] font-bold text-neutral-400 uppercase tracking-wider">COMMIT HISTORY</span>
                  {activeProject.gitCommits.map((c, i) => (
                    <div key={i} className="p-2 bg-[#252526] border border-[#3E3E42] rounded-lg">
                      <div className="font-semibold text-neutral-200">{c.message}</div>
                      <div className="text-[10px] text-neutral-400 mt-0.5">{c.author} • Just now</div>
                    </div>
                  ))}
                </div>
              </div>
            )}

            {/* 6. RUNNING PROCESSES SCREEN */}
            {currentScreen === 'running' && (
              <div className="p-3 space-y-3 text-xs">
                <div className="text-[10px] font-bold text-neutral-400 uppercase tracking-wider">ACTIVE BACKGROUND JOBS</div>
                {Object.keys(runningMetrics).length === 0 ? (
                  <div className="text-center py-12 text-neutral-500">
                    <Activity className="w-8 h-8 mx-auto mb-2 opacity-40" />
                    <p>No Python processes currently running</p>
                  </div>
                ) : (
                  (Object.values(runningMetrics) as ProcessMetricState[]).map(m => (
                    <div key={m.projectId} className="p-3 bg-[#252526] border border-emerald-900/50 rounded-xl space-y-2">
                      <div className="flex items-center justify-between">
                        <span className="font-bold text-neutral-100">{m.projectName}</span>
                        <button
                          onClick={handleStopProject}
                          className="px-2 py-0.5 bg-red-600/80 hover:bg-red-600 text-white rounded text-[10px]"
                        >
                          Stop
                        </button>
                      </div>
                      <div className="flex justify-between text-[11px] text-neutral-400">
                        <span>CPU: {m.cpu}%</span>
                        <span>RAM: {m.ramMb} MB</span>
                        <span>Port: {m.serverUrl ? m.serverUrl.split(':').pop() : 'N/A'}</span>
                      </div>
                    </div>
                  ))
                )}
              </div>
            )}

            {/* 7. SETTINGS SCREEN */}
            {currentScreen === 'settings' && (
              <div className="p-3 space-y-3 text-xs">
                <div className="bg-[#252526] border border-[#3E3E42] rounded-xl p-3 space-y-2">
                  <div className="font-bold text-neutral-200 flex items-center space-x-2">
                    <Bell className="w-4 h-4 text-amber-400" />
                    <span>Battery Optimization</span>
                  </div>
                  <p className="text-[11px] text-neutral-400">
                    Android restricts background CPU unless battery optimization is ignored for long-running bots and local web servers.
                  </p>
                </div>

                <div className="bg-[#252526] border border-[#3E3E42] rounded-xl p-3 space-y-1.5">
                  <div className="font-bold text-neutral-200">Engine Specs</div>
                  <div className="text-[11px] text-neutral-400">
                    • Chaquopy Python 3.11 Runtime<br />
                    • Architecture: arm64-v8a, x86_64<br />
                    • Foreground Service Type: specialUse<br />
                    • Storage: /data/user/0/com.localhost.py
                  </div>
                </div>
              </div>
            )}

          </div>

          {/* Bottom Mobile Navigation Bar */}
          <div className="bg-[#181818] border-t border-[#3E3E42] px-2 py-2 flex items-center justify-around text-[10px]">
            <button
              onClick={() => setCurrentScreen('home')}
              className={`flex flex-col items-center space-y-0.5 ${currentScreen === 'home' ? 'text-sky-400 font-semibold' : 'text-neutral-400 hover:text-neutral-200'}`}
            >
              <FolderTree className="w-4 h-4" />
              <span>Projects</span>
            </button>

            <button
              onClick={() => setCurrentScreen('dashboard')}
              className={`flex flex-col items-center space-y-0.5 ${currentScreen === 'dashboard' ? 'text-sky-400 font-semibold' : 'text-neutral-400 hover:text-neutral-200'}`}
            >
              <Activity className="w-4 h-4" />
              <span>Dashboard</span>
            </button>

            <button
              onClick={() => setCurrentScreen('editor')}
              className={`flex flex-col items-center space-y-0.5 ${currentScreen === 'editor' ? 'text-sky-400 font-semibold' : 'text-neutral-400 hover:text-neutral-200'}`}
            >
              <Code2 className="w-4 h-4" />
              <span>Editor</span>
            </button>

            <button
              onClick={() => setCurrentScreen('terminal')}
              className={`flex flex-col items-center space-y-0.5 ${currentScreen === 'terminal' ? 'text-sky-400 font-semibold' : 'text-neutral-400 hover:text-neutral-200'}`}
            >
              <TerminalIcon className="w-4 h-4" />
              <span>Terminal</span>
            </button>
          </div>

        </div>
      </div>

      {/* New Project Dialog Modal */}
      {showNewProjectModal && (
        <div className="fixed inset-0 bg-black/70 flex items-center justify-center p-4 z-50 animate-fadeIn">
          <div className="bg-[#252526] border border-[#3E3E42] rounded-xl p-5 max-w-sm w-full space-y-4 shadow-2xl">
            <h3 className="text-base font-bold text-neutral-100">Create Python Project</h3>
            <div className="space-y-3 text-xs">
              <div>
                <label className="text-neutral-400 block mb-1">Project Name</label>
                <input
                  type="text"
                  value={newProjectName}
                  onChange={e => setNewProjectName(e.target.value)}
                  className="w-full bg-[#1E1E1E] border border-[#3E3E42] rounded p-2 text-neutral-100 focus:outline-none focus:border-sky-500"
                />
              </div>

              <div>
                <label className="text-neutral-400 block mb-1">Template</label>
                <select
                  value={newTemplate}
                  onChange={e => setNewTemplate(e.target.value as any)}
                  className="w-full bg-[#1E1E1E] border border-[#3E3E42] rounded p-2 text-neutral-100 focus:outline-none focus:border-sky-500"
                >
                  <option value="flask">Flask Web Server (Port 5000)</option>
                  <option value="fastapi">FastAPI App (Port 8000)</option>
                  <option value="telegram">Telegram Bot Polling Worker</option>
                  <option value="empty">Basic Python Script</option>
                </select>
              </div>
            </div>

            <div className="flex justify-end space-x-2 pt-2">
              <button
                onClick={() => setShowNewProjectModal(false)}
                className="px-3 py-1.5 bg-neutral-700 hover:bg-neutral-600 text-neutral-200 rounded text-xs"
              >
                Cancel
              </button>
              <button
                onClick={handleCreateNewProject}
                className="px-4 py-1.5 bg-sky-600 hover:bg-sky-500 text-white rounded text-xs font-semibold"
              >
                Create Project
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
