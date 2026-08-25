/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

import React, { useState } from 'react';
import { 
  Smartphone, 
  FolderGit2, 
  BookOpen, 
  Download, 
  Github, 
  Terminal, 
  Play, 
  Cpu, 
  Layers, 
  CheckCircle2 
} from 'lucide-react';
import { MobileSimulator } from './components/MobileSimulator';
import { AndroidProjectInspector } from './components/AndroidProjectInspector';
import { ArchitectureDocs } from './components/ArchitectureDocs';
import { INITIAL_PROJECTS } from './defaultProjects';
import { WebPythonProject, ProcessMetricState, TerminalLog } from './types';
import JSZip from 'jszip';
import { ANDROID_STUDIO_PROJECT_FILES } from './androidFilesData';

export default function App() {
  const [activeTab, setActiveTab] = useState<'simulator' | 'inspector' | 'architecture'>('simulator');
  const [projects, setProjects] = useState<WebPythonProject[]>(INITIAL_PROJECTS);
  const [activeProjectId, setActiveProjectId] = useState<string>(INITIAL_PROJECTS[0].id);
  const [runningMetrics, setRunningMetrics] = useState<Record<string, ProcessMetricState>>({});
  const [logs, setLogs] = useState<TerminalLog[]>([
    {
      id: 'init_1',
      text: '🐍 PY LOCALHOST Native Android Runtime Engine Ready [Chaquopy 3.11]',
      type: 'system',
      timestamp: Date.now() - 5000
    },
    {
      id: 'init_2',
      text: '📦 Storage Manager initialized at /data/user/0/com.localhost.py/files',
      type: 'system',
      timestamp: Date.now() - 4000
    }
  ]);

  const handleDownloadProjectZip = async () => {
    const zip = new JSZip();
    ANDROID_STUDIO_PROJECT_FILES.forEach(file => {
      zip.file(file.path, file.content);
    });
    zip.file('gradle/wrapper/gradle-wrapper.properties', `distributionBase=GRADLE_USER_HOME\ndistributionPath=wrapper/dists\ndistributionUrl=https\\://services.gradle.org/distributions/gradle-8.10.2-all.zip\nnetworkTimeout=10000\nvalidateDistributionUrl=true\nzipStoreBase=GRADLE_USER_HOME\nzipStorePath=wrapper/dists\n`);
    zip.file('gradle.properties', `org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8\nandroid.useAndroidX=true\nandroid.nonTransitiveRClass=true\nkotlin.code.style=official\n`);

    const blob = await zip.generateAsync({ type: 'blob' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = 'PY LOCALHOSTIDE_AndroidStudio_Project.zip';
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    URL.revokeObjectURL(url);
  };

  return (
    <div className="min-h-screen bg-[#121212] text-neutral-200 flex flex-col font-sans selection:bg-sky-500 selection:text-white">
      {/* Top Navigation Bar */}
      <header className="bg-[#1E1E1E] border-b border-[#2D2D30] sticky top-0 z-40 px-4 py-2.5">
        <div className="max-w-7xl mx-auto flex flex-wrap items-center justify-between gap-3">
          
          {/* Logo & App Tag */}
          <div className="flex items-center space-x-3">
            <div className="w-8 h-8 rounded-lg bg-gradient-to-tr from-sky-600 to-emerald-500 flex items-center justify-center shadow-md">
              <span className="font-bold text-white font-mono text-sm">Py</span>
            </div>
            <div>
              <div className="flex items-center space-x-2">
                <h1 className="font-bold text-base tracking-tight text-white">PY LOCALHOST</h1>
                <span className="text-[10px] px-2 py-0.5 bg-emerald-950 text-emerald-400 border border-emerald-800 rounded font-mono font-medium">
                  Native Android Project
                </span>
              </div>
              <p className="text-[11px] text-neutral-400">Jetpack Compose • Chaquopy Embedded Python • Foreground Services</p>
            </div>
          </div>

          {/* View Mode Navigation Tabs */}
          <div className="flex items-center bg-[#181818] p-1 rounded-xl border border-[#3E3E42]">
            <button
              onClick={() => setActiveTab('simulator')}
              className={`px-3 py-1.5 rounded-lg text-xs font-semibold flex items-center space-x-1.5 transition ${
                activeTab === 'simulator' 
                  ? 'bg-sky-600 text-white shadow' 
                  : 'text-neutral-400 hover:text-neutral-200'
              }`}
            >
              <Smartphone className="w-3.5 h-3.5" />
              <span>Mobile IDE Live View</span>
            </button>

            <button
              onClick={() => setActiveTab('inspector')}
              className={`px-3 py-1.5 rounded-lg text-xs font-semibold flex items-center space-x-1.5 transition ${
                activeTab === 'inspector' 
                  ? 'bg-sky-600 text-white shadow' 
                  : 'text-neutral-400 hover:text-neutral-200'
              }`}
            >
              <FolderGit2 className="w-3.5 h-3.5" />
              <span>Android Studio Code</span>
            </button>

            <button
              onClick={() => setActiveTab('architecture')}
              className={`px-3 py-1.5 rounded-lg text-xs font-semibold flex items-center space-x-1.5 transition ${
                activeTab === 'architecture' 
                  ? 'bg-sky-600 text-white shadow' 
                  : 'text-neutral-400 hover:text-neutral-200'
              }`}
            >
              <BookOpen className="w-3.5 h-3.5" />
              <span>Architecture & CI</span>
            </button>
          </div>

          {/* Action Buttons */}
          <div className="flex items-center space-x-2">
            <button
              onClick={handleDownloadProjectZip}
              className="px-3.5 py-1.5 bg-emerald-600 hover:bg-emerald-500 text-white rounded-lg text-xs font-bold flex items-center space-x-1.5 shadow transition"
              title="Download Android Studio Project as ZIP"
            >
              <Download className="w-3.5 h-3.5" />
              <span className="hidden sm:inline">Export Android Studio ZIP</span>
              <span className="sm:hidden">ZIP</span>
            </button>
          </div>

        </div>
      </header>

      {/* Main Body Content */}
      <main className="flex-1 max-w-7xl w-full mx-auto p-3 sm:p-6">
        {activeTab === 'simulator' && (
          <MobileSimulator
            projects={projects}
            setProjects={setProjects}
            activeProjectId={activeProjectId}
            setActiveProjectId={setActiveProjectId}
            logs={logs}
            setLogs={setLogs}
            runningMetrics={runningMetrics}
            setRunningMetrics={setRunningMetrics}
          />
        )}

        {activeTab === 'inspector' && (
          <AndroidProjectInspector />
        )}

        {activeTab === 'architecture' && (
          <ArchitectureDocs />
        )}
      </main>

      {/* Footer */}
      <footer className="bg-[#181818] border-t border-[#2D2D30] py-3 px-4 text-center text-xs text-neutral-500 font-mono">
        PY LOCALHOST • Ready to clone into Android Studio & build with GitHub Actions CI
      </footer>
    </div>
  );
}
