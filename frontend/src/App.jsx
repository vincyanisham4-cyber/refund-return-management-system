import ReturnForm from "./components/ReturnForm";
import ReturnList from "./components/ReturnList";
function App() {

  return (
    <div>
      <h1>Refund Return Management System</h1>
      <p>Welcome to our application</p>
      <ReturnForm />
      <hr />
      <ReturnList />
    </div>
  );

}

export default App;