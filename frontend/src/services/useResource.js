import { useEffect, useState } from "react";
import { errorMessage } from "./workspaceService";

export default function useResource(load) {
  const [result, setResult] = useState({ loading: true });
  useEffect(() => {
    let active = true;
    load().then(
      (data) => { if (active) setResult({ data }); },
      (error) => { if (active) setResult({ error: errorMessage(error) }); }
    );
    return () => { active = false; };
  }, [load]);
  return result;
}
