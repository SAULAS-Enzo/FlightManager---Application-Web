import './styles/global.css';
import { BrowserRouter  as Router, Routes, Route } from 'react-router-dom' ;
import Home from './pages/Home';
import Header from './components/header'
import Footer from './components/footer'
import EncyclopedieHome from './pages/encyclopedie/EncyclopedieHome';
import Connexion from './pages/utilisateur/Connexion';
import Inscription from './pages/utilisateur/Inscription';
import Profil from './pages/utilisateur/Profil';

function App() {
  return (
    <Router>
      <Header/>
      <Routes>
        <Route path='/' element={<Home/>}/>
        <Route path='/home' element={<Home/>}/>

        <Route path='/connexion' element={<Connexion/>}/>
        <Route path='/inscription' element={<Inscription/>}/>
        <Route path='/profil' element={<Profil/>}/>

        <Route path='/encyclopedie' element={<EncyclopedieHome/>}/>
        <Route path='/navigation' element={<Home/>}/>
        <Route path='/quizz' element={<Home/>}/>
        
      </Routes>
      <Footer/>
    </Router>
  );
}

export default App;