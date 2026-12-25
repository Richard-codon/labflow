import { Link, NavLink } from 'react-router-dom';

function NavBar() {
  return (
    <nav className="navbar">
      <Link to="/" className="brand">LabFlow</Link>
      <div className="links">
        <NavLink to="/dashboard">Dashboard</NavLink>
        <NavLink to="/testcases">Test Cases</NavLink>
        <NavLink to="/executions">Executions</NavLink>
        <NavLink to="/defects">Defects</NavLink>
      </div>
    </nav>
  );
}

export default NavBar;
