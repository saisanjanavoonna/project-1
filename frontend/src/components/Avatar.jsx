import { useState } from "react";

export default function Avatar({ user }) {
  const [failed, setFailed] = useState(false);
  const initials = user?.name?.trim().split(/\s+/).slice(0, 2).map((word) => word[0]).join("") || "?";

  return <span className="workspace-avatar" aria-hidden="true">
    {user?.profile && !failed
      ? <img src={user.profile} alt="" onError={() => setFailed(true)} />
      : initials}
  </span>;
}
