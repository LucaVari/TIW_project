{

    let cart = [];


    // page components
    let header, welcomeText, searchBar, lastSeenProd, searchList, productInfo, cartDisplay, OrderDisplay,
        pageOrchestrator = new PageOrchestrator(); // main controller

    window.addEventListener("load", () => {
        if (sessionStorage.getItem("mail") == null) {
            window.location.href = "index.html";
        } else {
            pageOrchestrator.start();
        }
    }, false);


    function Header(options) {
        this.header = options["header"];
        this.header_goToHome = options["header_goToHome"];
        this.header_goToCart = options["header_goToCart"];
        this.header_goToOrders = options["header_goToOrders"];
        this.orchesrator = options["orchestrator"];

        this.header_goToHome.addEventListener('click', () => {
            this.orchesrator.resetToHome();
        });
        this.header_goToCart.addEventListener('click', () => {
            this.orchesrator.showCart();
        });
        this.header_goToOrders.addEventListener('click', () => {
            this.orchesrator.resetToHome();
        });
    }

    function WelcomeMessage(_username, messagebox, messagecontainer) {
        this.username = _username;
        this.messagebox = messagebox;

        this.show = function () {
            this.messagebox.style.display = "block";
            messagecontainer.textContent = this.username;
        }

        this.hide = function () {
            this.messagebox.style.display = "none";
            ;
        }
    }

    function LastSeenProduct(recommendedProductsBox, recommendedProductsList, orchestrator) {
        this.recommendedProductsList = recommendedProductsList;
        this.recommendedProductsBox = recommendedProductsBox;
        this.orchestrator = orchestrator;


        this.hide = function () {
            this.recommendedProductsBox.style.display = "none";
        }

        this.show = function () {
            this.recommendedProductsBox.style.display = "block";
            var self = this;
            makeCall("GET", "GetRecommendedProduct", null,
                function (req) {
                    if (req.readyState === 4) {
                        var message = req.responseText;
                        if (req.status === 200) {
                            var products = JSON.parse(req.responseText);
                            self.update(products);
                        } else if (req.status === 500) {
                            console.error(message);
                        }
                    }
                }
            );
        }

        this.update = function (products) {
            var productElement, productImage, productName, sellPrice, arrowIcon, listPrice;
            var self = this;
            self.recommendedProductsList.innerHTML = "";

            products.forEach(function (product) {
                productElement = document.createElement('div');
                productElement.setAttribute('class', 'recommended-product');

                productImage = document.createElement('img');
                productImage.setAttribute('src', "data:image/jpeg;base64," + product.product.image);
                productImage.setAttribute('alt', 'Product Image');
                productImage.setAttribute('class', 'product-image');
                productElement.appendChild(productImage);

                productName = document.createElement('p');
                productName.setAttribute('class', 'product-name');
                productName.textContent = product.product.name;
                productElement.appendChild(productName);

                sellPrice = document.createElement('s');
                sellPrice.setAttribute('class', 'list-price');
                sellPrice.textContent = product.sell_price + ' €';
                productElement.appendChild(sellPrice);

                arrowIcon = document.createElement('span');
                arrowIcon.innerHTML = ' &#8594 ';
                productElement.appendChild(arrowIcon);

                listPrice = document.createElement('span');
                listPrice.setAttribute('class', 'list-price');
                listPrice.textContent = product.list_price + ' €';
                productElement.appendChild(listPrice);

                productElement.addEventListener('click', function () {
                    console.log('Product clicked:', product.product.id);
                    makeCall("GET", "GetMoreInfo?productId=" + product.product.id, null,
                        function (req) {
                            if (req.readyState === 4) {
                                var message = req.responseText;
                                if (req.status === 200) {
                                    var productInfo = JSON.parse(req.responseText);
                                    orchestrator.displayProductInfo(productInfo);
                                } else if (req.status === 400) {
                                    alert("Bad request");
                                }
                            }
                        }
                    );
                });
                self.recommendedProductsList.appendChild(productElement);
            });
            //recommendedProductsBox.add();
        }

    }

    function SearchBar(searchBarBox, searchForm, searchInput, searchButton, errorMessage, orchestrator) {
        this.searchBarBox = searchBarBox;
        this.searchForm = searchForm;
        this.searchInput = searchInput;
        this.searchButton = searchButton;
        this.errorMessage = errorMessage;
        this.orchestrator = orchestrator;

        this.searchButton.addEventListener('click', (event) => {
            event.preventDefault();
            //check if the input is empty
            if (this.searchInput.value === "") {
                this.errorMessage.textContent = "Please insert a product name";
            } else {
                makeCall("GET", "FindResults?keyWords=" + searchInput.value, null,
                    function (req) {
                        if (req.readyState === 4) {
                            var message = req.responseText;
                            if (req.status === 200) {
                                var results = JSON.parse(req.responseText);
                                orchestrator.displaySearchResults(results, searchInput.value);
                            } else if (req.status === 500) {
                                errorMessage.textContent = message;
                            } else if (req.status === 400) {
                                errorMessage.textContent = message;
                            } else if (req.status === 204) {
                                errorMessage.textContent = "Not possible to recover shop product";
                            }
                        }
                    }
                );
            }
        });

        this.hide = function () {
            this.searchBarBox.style.display = "none";
        }

        this.show = function () {
            this.searchBarBox.style.display = "block";
        }
    }

    function SearchList(resultsBox, keyWordText, resultsList, orchestrator) {
        this.resultsBox = resultsBox;
        this.keyWordText = keyWordText;
        this.resultsList = resultsList;
        this.orchestrator = orchestrator;

        this.hide = function () {
            this.resultsBox.style.display = "none";
        }

        this.show = function (results, keyWord) {
            this.update(results, keyWord);
            this.resultsBox.style.display = "block";
        }

        this.update = function (results, keyWord) {
            var keyWordText = document.getElementById("keyWord");
            keyWordText.textContent = keyWord;

            var resultsList = document.getElementById("result_list");
            resultsList.innerHTML = "";

            results.forEach(function (result) {
                var resultProductDiv = document.createElement("div");
                resultProductDiv.setAttribute("id", "result_product");

                var productCodeSpan = document.createElement("span");
                productCodeSpan.setAttribute("id", "res_product_code");
                productCodeSpan.textContent = result.product.id;
                resultProductDiv.appendChild(document.createTextNode("Cod: "));
                resultProductDiv.appendChild(productCodeSpan);
                resultProductDiv.appendChild(document.createTextNode(" \u2192 "));

                var productNameSpan = document.createElement("span");
                productNameSpan.setAttribute("id", "res_product_name");
                productNameSpan.textContent = result.product.name;
                resultProductDiv.appendChild(productNameSpan);

                var sellPriceParagraph = document.createElement("p");
                var sellPriceSpan = document.createElement("span");
                sellPriceSpan.setAttribute("id", "res_sell_price");
                sellPriceSpan.textContent = result.sell_price + " €";
                sellPriceParagraph.appendChild(document.createTextNode("Prezzo: "));
                sellPriceParagraph.appendChild(sellPriceSpan);

                var productListForm = document.createElement("form");
                productListForm.setAttribute("id", "product_list_form");
                productListForm.setAttribute("action", "");

                var infoButton = document.createElement("input");
                infoButton.setAttribute("class", "info_button");
                infoButton.setAttribute("type", "button");
                infoButton.setAttribute("value", "Info");

                productListForm.appendChild(infoButton);

                resultsList.appendChild(resultProductDiv);
                resultsList.appendChild(sellPriceParagraph);
                resultsList.appendChild(productListForm);

                infoButton.addEventListener("click", function () {
                    console.log("Product clicked:", result.product.id);
                    makeCall("GET", "GetMoreInfo?productId=" + result.product.id, null, function (req) {
                        if (req.readyState === 4) {
                            var message = req.responseText;
                            if (req.status === 200) {
                                var productInfo = JSON.parse(req.responseText);
                                orchestrator.displayProductInfo(productInfo);
                            } else if (req.status === 400) {
                                alert("Bad request");
                            }
                        }
                    });
                });
            });
        };


    }

    function ProdInfo(options) {
        this.productInfoBox = options["productInfoBox"];
        this.name = options["infoName"];
        this.description = options["infoDescription"];
        this.img = options["infoImg"];
        this.code = options["infoCode"];
        this.category = options["infoCategory"];
        this.infoSupplierList = options["infoSupplierList"];
        this.orchestrator = options["orchestrator"];

        this.hide = function () {
            this.productInfoBox.style.display = "none";
        }

        this.show = function (productInfo) {
            this.productInfoBox.style.display = "block";
            ;
            var self = this;
            var product = JSON.parse(productInfo.specificProduct);
            self.name.textContent = product.name;
            self.description.textContent = product.description;
            self.code.textContent = product.id;
            self.category.textContent = product.category_id;
            self.img.setAttribute('src', "data:image/jpeg;base64," + product.image);
            self.img.setAttribute('alt', 'Product Image');

            // Display supplier info
            var suppList = JSON.parse(productInfo.supplierList);
            this.infoSupplierList.innerHTML = ''; // Clear previous supplier info

            suppList.forEach(function (supplier) {
                var infoSupplier = document.createElement('div');
                infoSupplier.setAttribute('class', 'info_supplier');

                var supplierName = document.createElement('p');
                supplierName.textContent = 'SHOP: ' + supplier.supplier.name;
                infoSupplier.appendChild(supplierName);

                var rating = document.createElement('i');
                rating.textContent = 'Rating: ' + supplier.supplier.rating + ' su 5';
                infoSupplier.appendChild(rating);

                var sellPrice = document.createElement('p');
                sellPrice.setAttribute('class', 'sell-price');
                sellPrice.innerHTML = '<s class="list-price">' + supplier.list_price + ' &#8364</s> &#8594 ' + supplier.sell_price + ' &#8364';
                infoSupplier.appendChild(sellPrice);

                var shippingPolicyList = document.createElement('ul');
                if (supplier.supplier.hasOwnProperty('shipPolicies')) {
                    supplier.supplier.shipPolicies.forEach(function (policy) {
                        var shippingPolicyItem = document.createElement('li');
                        shippingPolicyItem.textContent = 'Da ' + policy.min + ' a ' + policy.max + ' --> ' + policy.price + ' &#8364';
                        shippingPolicyList.appendChild(shippingPolicyItem);
                    });
                }
                infoSupplier.appendChild(shippingPolicyList);

                var freeShipping = document.createElement('li');
                freeShipping.textContent = 'Gratis se superi ' + supplier.supplier.free_ship + ' €';
                shippingPolicyList.appendChild(freeShipping);

                var totalProdQuantity = document.createElement('p');
                totalProdQuantity.textContent = 'Prodotti già nel carrello: ' + "0";
                infoSupplier.appendChild(totalProdQuantity);

                var totalProdPrice = document.createElement('p');
                totalProdPrice.textContent = 'Spesa parziale: ' + "0" + ' €';
                infoSupplier.appendChild(totalProdPrice);


                var addToCartForm = document.createElement('form');
                addToCartForm.setAttribute('action', "");

                var quantityInput = document.createElement('input');
                quantityInput.setAttribute('type', 'number');
                quantityInput.setAttribute('name', 'quantity');
                quantityInput.setAttribute('value', '1');
                addToCartForm.appendChild(quantityInput);


                var submitButton = document.createElement('input');
                submitButton.setAttribute('type', 'button');
                submitButton.setAttribute('value', 'Aggiungi al carrello');
                addToCartForm.appendChild(submitButton);

                submitButton.addEventListener('click', function () {
                    console.log('Add to cart clicked:', product.id, supplier.supplier.id, quantityInput.value);
                    //check if supplier is already in cart
                    let foundS = false;
                    for (let i = 0; i < cart.length; i++) {
                        if (cart[i].supplier.id === supplier.supplier.id) {
                            foundS = true;
                            //check if product is already in cart
                            let foundP = false;
                            for (let j = 0; j < cart[i].products.length; j++) {
                                if (cart[i].products[j].product.id === product.id) {
                                    foundP = true;
                                    cart[i].products[j].quantity += parseInt(quantityInput.value);
                                }
                            }
                            if (!foundP) {
                                cart[i].products.push({product: product, quantity: parseInt(quantityInput.value)});
                            }
                        }
                    }
                    if (!foundS) {
                        cart.push({
                            supplier: supplier,
                            products: [{product: product, quantity: parseInt(quantityInput.value)}]
                        });
                    }

                    sessionStorage.setItem("cart", JSON.stringify(cart));

                    self.orchestrator.showCart();
                });

                infoSupplier.appendChild(addToCartForm);

                self.infoSupplierList.appendChild(infoSupplier);
            });


        }
    }

    function CartDisplay(cartbox) {
        this.cartbox = cartbox;

        this.show = function () {
            this.cartbox.style.display = "block";
            ;
        }

        this.hide = function () {
            this.cartbox.style.display = "none";
        }
    }


    function PageOrchestrator() {

        this.start = function () {
            cart = [];
            header = new Header({
                "header": document.getElementById("header"),
                "header_goToHome": document.getElementById("header_goToHome"),
                "header_goToCart": document.getElementById("header_goToCart"),
                "header_goToOrders": document.getElementById("header_goToOrders"),
                "orchestrator": this
            });
            welcomeText = new WelcomeMessage(sessionStorage.getItem("name") + " " + sessionStorage.getItem("surname"), document.getElementById("welcome_message_box"), document.getElementById("id_username"));
            searchBar = new SearchBar(document.getElementById("search_bar_box"), document.getElementById("search_form"), document.getElementById("search_bar"), document.getElementById("search_button"),document.getElementById("error_message"), this);
            lastSeenProd = new LastSeenProduct(document.getElementById("recommended_products_box"), document.getElementById("recommended_products_list"), this);
            searchList = new SearchList(document.getElementById("result_list_box"), document.getElementById("keyWord"), document.getElementById(result_list), this);
            productInfo = new ProdInfo({
                "productInfoBox": document.getElementById("product_info_box"),
                "infoName": document.getElementById("info_name"),
                "infoDescription": document.getElementById("info_description"),
                "infoImg": document.getElementById("info_image"),
                "infoCode": document.getElementById("info_code"),
                "infoCategory": document.getElementById("info_category"),
                "infoSupplierList": document.getElementById("info_supplier_list"),
                "orchestrator": this
            });
            cartDisplay = new CartDisplay(document.getElementById("cart_box"));

            welcomeText.show();
            lastSeenProd.show();
            searchBar.show();
            searchList.hide();
            productInfo.hide();
            cartDisplay.hide();

            document.querySelector("a[href='Logout']").addEventListener('click', () => {
                window.sessionStorage.removeItem('username');
            })
        }

        this.resetToHome = function () {
            welcomeText.show();
            lastSeenProd.show();
            searchBar.show();
            searchList.hide();
            productInfo.hide();
            cartDisplay.hide();
        }

        this.displayProductInfo = function (product) {
            welcomeText.hide();
            lastSeenProd.hide();
            searchBar.hide();
            productInfo.show(product);
            cartDisplay.hide();
        }

        this.displaySearchResults = function (products, keyWord) {
            welcomeText.hide();
            lastSeenProd.hide();
            searchBar.hide();
            searchList.show(products, keyWord);
            productInfo.hide();
            cartDisplay.hide();
        }

        this.showCart = function () {
            welcomeText.hide();
            lastSeenProd.hide();
            searchBar.hide();
            searchList.hide();
            productInfo.hide();
            cartDisplay.show();
        }

    }
}
