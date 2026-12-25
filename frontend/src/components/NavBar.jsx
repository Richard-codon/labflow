import { Link, NavLink } from 'react-router-dom';

function NavBar() {
  return (
    <nav className="navbar">
      <Link to="/" className="brand">LabFlow</Link>
      <div className="links">
        <NavLink to="/testcases">Test Cases</NavLink>
      </div>
    </nav>
  );
}

export default NavBar;
