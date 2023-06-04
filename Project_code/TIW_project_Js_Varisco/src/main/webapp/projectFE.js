{

    // page components
    let welcomeText,
        pageOrchestrator = new PageOrchestrator(); //

    window.addEventListener("load", () => {
        if (sessionStorage.getItem("mail") == null) {
            window.location.href = "index.html";
        } else {
            pageOrchestrator.start(); // initialize the components
            pageOrchestrator.refresh();
        } // display initial content
    }, false);

    function WelcomeMessage(_username, messagebox, messagecontainer) {
        this.username = _username;
        this.messagebox = messagebox;

        this.show = function () {
            messagecontainer.textContent = this.username;
        }

        this.hide = function () {
            this.messagebox.style.visibility = "hidden";
        }
    }


    function LastSeenProduct(_products, messagecontainer) {
        this.products = _products;
        this.show = function () {
            messagecontainer.textContent = this.products;
        }
    }

    function PageOrchestrator() {


        this.start = function () {
            welcomeText = new WelcomeMessage(sessionStorage.getItem("name") +" " + sessionStorage.getItem("surname"), document.getElementById("welcome_message_box"), document.getElementById("id_username"));

        }

        this.refresh = function () {
            welcomeText.hide();
        }
    }

}