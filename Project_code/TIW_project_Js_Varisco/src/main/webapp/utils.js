/**
 * AJAX call management
 */

function makeCall(method, url, formElement, cback, reset = true) {
    var req = new XMLHttpRequest(); // visible by closure
    req.onreadystatechange = function() {
        cback(req)
    }; // closure
    req.open(method, url);
    if (formElement == null) {
        req.send();
    } else {
        req.send(new FormData(formElement));
    }
    if (formElement !== null && reset === true) {
        formElement.reset();
    }
}

function makeCallWithVariable(method, url, parameter, cback, reset = true) {
    var req = new XMLHttpRequest(); // visible by closure
    req.onreadystatechange = function() {
        cback(req)
    }; // closure
    req.open(method, url);
    req.setRequestHeader("Content-Type", "application/x-www-form-urlencoded");
    if (parameter == null) {
        req.send();
    } else {
        console.log("parameter:");
        console.log(parameter);
        var jsonParameter = JSON.stringify(parameter);
        var encodedCartParameter = encodeURIComponent(jsonParameter);
        var params = "cart=" + encodedCartParameter;
        req.send(params);
    }
}
