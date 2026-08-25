import React, { useState } from 'react';
import { 
  Folder, 
  FileCode, 
  Download, 
  Copy, 
  Check, 
  ShieldCheck, 
  ExternalLink, 
  Layers, 
  GitBranch, 
  Sparkles 
} from 'lucide-react';
import JSZip from 'jszip';
import { ANDROID_STUDIO_PROJECT_FILES, AndroidStudioFile } from '../androidFilesData';

export const AndroidProjectInspector: React.FC = () => {
  const [selectedFile, setSelectedFile] = useState<AndroidStudioFile>(ANDROID_STUDIO_PROJECT_FILES[0]);
  const [copied, setCopied] = useState<boolean>(false);
  const [isExporting, setIsExporting] = useState<boolean>(false);

  const handleCopy = () => {
    navigator.clipboard.writeText(selectedFile.content);
    setCopied(true);
    setTimeout(() => setCopied(false), 2000);
  };

  const handleDownloadZip = async () => {
    setIsExporting(true);
    try {
      const zip = new JSZip();

      // Populate files into zip with correct directory structure
      ANDROID_STUDIO_PROJECT_FILES.forEach(file => {
        zip.file(file.path, file.content);
      });

      // Add gradlew scripts & wrapper properties
      zip.file('gradle/wrapper/gradle-wrapper.properties', `distributionBase=GRADLE_USER_HOME\ndistributionPath=wrapper/dists\ndistributionUrl=https\\://services.gradle.org/distributions/gradle-8.11.1-bin.zip\nnetworkTimeout=10000\nvalidateDistributionUrl=true\nzipStoreBase=GRADLE_USER_HOME\nzipStorePath=wrapper/dists\n`);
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
    } catch (e) {
      console.error('ZIP generation failed', e);
    } finally {
      setIsExporting(false);
    }
  };

  return (
    <div className="bg-[#1E1E1E] border border-neutral-800 rounded-xl overflow-hidden shadow-2xl flex flex-col h-[740px]">
      {/* Header Banner */}
      <div className="bg-[#252526] px-4 py-3 border-b border-[#3E3E42] flex flex-wrap items-center justify-between gap-2">
        <div className="flex items-center space-x-2">
          <div className="p-1.5 bg-emerald-950 text-emerald-400 rounded border border-emerald-800/60">
            <ShieldCheck className="w-5 h-5" />
          </div>
          <div>
            <h2 className="font-bold text-sm text-neutral-100 flex items-center space-x-2">
              <span>Android Studio Project Repository</span>
              <span className="text-[10px] px-2 py-0.5 bg-sky-950 text-sky-400 border border-sky-800 rounded font-mono">
                Gradle 8.11 • Kotlin 2.1 • AGP 8.8
              </span>
            </h2>
            <p className="text-xs text-neutral-400">
              All files are generated on disk ready for Android Studio VCS Clone and GitHub Actions CI.
            </p>
          </div>
        </div>

        <button
          onClick={handleDownloadZip}
          disabled={isExporting}
          className="px-3.5 py-1.5 bg-emerald-600 hover:bg-emerald-500 text-white rounded-lg text-xs font-bold flex items-center space-x-1.5 shadow transition"
        >
          <Download className="w-4 h-4" />
          <span>{isExporting ? 'Packaging ZIP...' : 'Download Android Studio ZIP'}</span>
        </button>
      </div>

      {/* Main Split Layout: File Tree + Code Viewer */}
      <div className="flex-1 flex overflow-hidden">
        {/* Left File Tree Column */}
        <div className="w-72 bg-[#252526]/80 border-r border-[#3E3E42] flex flex-col overflow-y-auto">
          <div className="p-3 text-[11px] font-bold text-neutral-400 uppercase tracking-wider border-b border-[#3E3E42]/60">
            PROJECT FILES ({ANDROID_STUDIO_PROJECT_FILES.length})
          </div>

          <div className="p-2 space-y-1">
            {ANDROID_STUDIO_PROJECT_FILES.map(file => {
              const isSelected = selectedFile.path === file.path;
              return (
                <button
                  key={file.path}
                  onClick={() => setSelectedFile(file)}
                  className={`w-full text-left px-2.5 py-2 rounded-lg text-xs font-mono flex items-center space-x-2 transition ${
                    isSelected 
                      ? 'bg-sky-600/20 text-sky-300 border border-sky-600/40 font-semibold' 
                      : 'text-neutral-400 hover:bg-[#333333]/50 hover:text-neutral-200'
                  }`}
                >
                  <FileCode className={`w-3.5 h-3.5 ${
                    file.category === 'gradle' ? 'text-amber-400' :
                    file.category === 'kotlin' ? 'text-purple-400' :
                    file.category === 'manifest' ? 'text-emerald-400' :
                    file.category === 'workflow' ? 'text-sky-400' : 'text-neutral-400'
                  }`} />
                  <span className="truncate">{file.path}</span>
                </button>
              );
            })}
          </div>
        </div>

        {/* Right Code Viewer Column */}
        <div className="flex-1 flex flex-col bg-[#1E1E1E]">
          {/* File Header Bar */}
          <div className="bg-[#252526] px-4 py-2 border-b border-[#3E3E42] flex items-center justify-between text-xs font-mono">
            <span className="text-neutral-300 font-semibold">{selectedFile.path}</span>
            <button
              onClick={handleCopy}
              className="px-2.5 py-1 bg-neutral-700 hover:bg-neutral-600 text-neutral-200 rounded flex items-center space-x-1 transition text-[11px]"
            >
              {copied ? <Check className="w-3.5 h-3.5 text-emerald-400" /> : <Copy className="w-3.5 h-3.5" />}
              <span>{copied ? 'Copied' : 'Copy File'}</span>
            </button>
          </div>

          {/* Code Viewer */}
          <div className="flex-1 p-4 overflow-auto font-mono text-[12px] leading-relaxed text-neutral-200 bg-[#1E1E1E]">
            <pre className="whitespace-pre">
              <code>{selectedFile.content}</code>
            </pre>
          </div>
        </div>
      </div>
    </div>
  );
};
