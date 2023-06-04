/**
 * Login management
 */

(function () { // avoid variables ending up in the global scope

    document.getElementById("login-button").addEventListener('click', (e) => {
        var form = e.target.closest("form");
        if (form.checkValidity()) {
            makeCall("POST", 'CheckLogin', e.target.closest("form"),
                function (x) {
                    if (x.readyState == XMLHttpRequest.DONE) {
                        var message = x.responseText;
                        switch (x.status) {
                            case 200:
                                var user = JSON.parse(x.responseText);
                                //set session storage variables
                                sessionStorage.setItem('mail', user.mail);
                                sessionStorage.setItem('name', user.name);
                                sessionStorage.setItem('surname', user.surname);

                                window.location.href = "home.html";
                                break;
                            case 400: // bad request
                                document.getElementById("errormessage").textContent = message;
                                break;
                            case 401: // unauthorized
                                document.getElementById("errormessage").textContent = message;
                                break;
                            case 500: // server error
                                document.getElementById("errormessage").textContent = message;
                                break;
                        }
                    }
                }
            );
        } else {
            form.reportValidity();
        }
    });

})();