import { Component } from "react";

export class StudentLifecycleClass extends Component {
  state = { count: 0 };

  componentDidMount() { console.log("componentDidMount()"); }
  componentDidUpdate(_, prevState) {
    if (prevState.count !== this.state.count) console.log("componentDidUpdate()", this.state.count);
  }
  componentWillUnmount() { console.log("componentWillUnmount()"); }

  render() {
    return (
      <button onClick={() => this.setState((s) => ({ count: s.count + 1 }))}>
        Class Count: {this.state.count}
      </button>
    );
  }
}
