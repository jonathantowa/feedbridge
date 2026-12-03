let useAccountHook=()=>({});
export function configureAccountHook(hook){useAccountHook=hook;}
export function useAccount(){return useAccountHook();}
