import {defineConfig,loadEnv} from 'vite';
import react from '@vitejs/plugin-react';
import {fileURLToPath} from 'node:url';

export default defineConfig(({command,mode})=>{
  const env=loadEnv(mode,process.cwd(),'');
  const backend=env.VITE_API_PROXY_TARGET||'http://127.0.0.1:8080';
  return {
    plugins:[react()],
    base:command==='build'?'/react/':'/',
    build:{
      outDir: fileURLToPath(
          new URL('../backend/src/main/resources/static/react/', import.meta.url)),
      emptyOutDir:true,
      cssCodeSplit:false,
      rolldownOptions:{output:{
        entryFileNames:'assets/index.js',
        chunkFileNames:'assets/[name]-[hash].js',
        assetFileNames:asset=>{
          const names=asset.names||[asset.name||''];
          return names.some(name=>name.endsWith('.css'))?'assets/app.css':'assets/[name]-[hash][extname]';
        },
      }},
    },
    server:{host:'127.0.0.1',port:5173,strictPort:true,
      proxy:{'/api':{target:backend,changeOrigin:true}},
      fs:{deny:['.env','.env.*','*.{crt,pem}','**/.git/**','**/.tmp/**','**/*.sqlite*']},
    },
    preview:{host:'127.0.0.1',port:4173,strictPort:true},
  };
});
