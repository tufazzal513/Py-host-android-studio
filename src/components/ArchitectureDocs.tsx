import React from 'react';
import { Shield, Terminal, Cpu, HardDrive, Wifi, Zap, GitBranch, Bell } from 'lucide-react';

export const ArchitectureDocs: React.FC = () => {
  return (
    <div className="bg-[#1E1E1E] border border-neutral-800 rounded-xl p-6 text-neutral-300 space-y-6 max-w-4xl mx-auto">
      <div>
        <h2 className="text-xl font-bold text-neutral-100 flex items-center space-x-2">
          <Zap className="w-6 h-6 text-amber-400" />
          <span>PyMobile IDE Native Architecture & Android Blueprint</span>
        </h2>
        <p className="text-sm text-neutral-400 mt-1">
          Technical breakdown of embedded Chaquopy execution, process lifecycles, and Android OS constraints.
        </p>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-4 text-xs">
        {/* 1. Runtime Engine */}
        <div className="p-4 bg-[#252526] border border-[#3E3E42] rounded-xl space-y-2">
          <div className="font-bold text-sm text-neutral-100 flex items-center space-x-2">
            <Cpu className="w-4 h-4 text-sky-400" />
            <span>Embedded Python Runtime</span>
          </div>
          <p className="text-neutral-400 leading-relaxed">
            Runs via Chaquopy embedded engine directly on the phone's CPU and RAM without cloud dependencies. Supports Python 3.11, 3.12, and 3.13 with native pre-built wheel resolution for ARM64 and x86_64 ABIs.
          </p>
        </div>

        {/* 2. Foreground Service */}
        <div className="p-4 bg-[#252526] border border-[#3E3E42] rounded-xl space-y-2">
          <div className="font-bold text-sm text-neutral-100 flex items-center space-x-2">
            <Bell className="w-4 h-4 text-emerald-400" />
            <span>Persistent Foreground Service</span>
          </div>
          <p className="text-neutral-400 leading-relaxed">
            Long-running background tasks (Telegram bots, Discord listeners, Flask servers) bind to a persistent Android Foreground Service with ongoing notification controls (Stop/Restart) to prevent premature OS task killing.
          </p>
        </div>

        {/* 3. Local Web Servers */}
        <div className="p-4 bg-[#252526] border border-[#3E3E42] rounded-xl space-y-2">
          <div className="font-bold text-sm text-neutral-100 flex items-center space-x-2">
            <Wifi className="w-4 h-4 text-amber-400" />
            <span>Local & LAN Server Discovery</span>
          </div>
          <p className="text-neutral-400 leading-relaxed">
            When Flask or FastAPI binds to <code className="text-sky-300">0.0.0.0:5000</code> or <code className="text-sky-300">8000</code>, PyMobile IDE scans network interfaces to provide immediate loopback (<code className="text-emerald-400">127.0.0.1</code>) and Wi-Fi LAN access links for testing on other local devices.
          </p>
        </div>

        {/* 4. Security & Zip Slip */}
        <div className="p-4 bg-[#252526] border border-[#3E3E42] rounded-xl space-y-2">
          <div className="font-bold text-sm text-neutral-100 flex items-center space-x-2">
            <Shield className="w-4 h-4 text-purple-400" />
            <span>Zip Slip & Sandbox Security</span>
          </div>
          <p className="text-neutral-400 leading-relaxed">
            Strict canonical path assertions (<code className="text-sky-300">canonicalPath.startsWith(targetDir)</code>) prevent malicious archives from extracting files outside the project directory. Environment variables and tokens are masked in output logs.
          </p>
        </div>
      </div>

      {/* GitHub Workflow Info */}
      <div className="p-4 bg-[#252526] border border-[#3E3E42] rounded-xl space-y-3">
        <h3 className="font-bold text-sm text-neutral-100 flex items-center space-x-2">
          <GitBranch className="w-4 h-4 text-sky-400" />
          <span>Android Studio VCS Clone Workflow</span>
        </h3>
        <ol className="list-decimal list-inside space-y-1.5 text-xs text-neutral-300 font-mono">
          <li>Push this repository directly to GitHub.</li>
          <li>Open Android Studio → <b>File → New → Project from Version Control...</b></li>
          <li>Paste repository URL → Click <b>Clone</b>.</li>
          <li>Gradle sync automatically completes with Java 17 / AGP 8.8.</li>
          <li>Click <b>Run (Shift + F10)</b> to launch PyMobile IDE on your device or emulator.</li>
        </ol>
      </div>
    </div>
  );
};
