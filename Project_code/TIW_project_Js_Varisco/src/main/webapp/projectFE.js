{

    // page components
    let welcomeText, searchBar, lastSeenProd, searchList, prodInfo, cartDisplay, OrderDisplay,
        pageOrchestrator = new PageOrchestrator(); // main controller

    window.addEventListener("load", () => {
        if (sessionStorage.getItem("username") == null) {
            window.location.href = "index.html";
        } else {
            pageOrchestrator.start(); // initialize the components
            pageOrchestrator.refresh();
        } // display initial content
    }, false);

    function welcomeMessage(_username, messagecontainer) {
        this.username = _username;
        this.show = function() {
            messagecontainer.textContent = this.username;
        }
    }

    function lastSeenProduct(_products, messagecontainer) {
        this.products = _products;
        this.show = function() {
            messagecontainer.textContent = this.products;
        }
    }

}