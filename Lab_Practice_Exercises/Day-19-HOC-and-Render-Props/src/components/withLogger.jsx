import { useEffect } from "react";

export function withLogger(WrappedComponent, label) {
  return function LoggedComponent(props) {
    useEffect(() => {
      console.log(`[HOC] ${label} mounted`, props);
      return () => console.log(`[HOC] ${label} unmounted`);
    }, []);
    return <WrappedComponent {...props} />;
  };
}
