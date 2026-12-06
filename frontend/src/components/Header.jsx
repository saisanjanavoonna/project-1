import { Search } from "lucide-react";

export default function Header({ searchable, search, onSearch }) {
  return <header className="workspace-header">
    {searchable && <label className="workspace-search">
      <Search size={17} aria-hidden="true" />
      <input type="search" aria-label="Search issues" placeholder="Search issues by summary or description"
        value={search} onChange={(event) => onSearch(event.target.value)} />
    </label>}
    <span className="workspace-brand">Issue Tracking System</span>
  </header>;
}
