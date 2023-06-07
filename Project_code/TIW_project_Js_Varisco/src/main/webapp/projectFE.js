{

    let cart = [];


    // page components
    let header, welcomeText, searchBar, lastSeenProd, searchList, productInfo, cartDisplay, orderDisplay,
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
            this.orchesrator.showOrders();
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

                var hoverWindowContainer = document.createElement('div');
                hoverWindowContainer.setAttribute('class', 'hover-window-container');
                infoSupplier.appendChild(hoverWindowContainer);


                var totalProdQuantity = document.createElement('p');
                totalProdQuantity.textContent = 'Prodotti già nel carrello: ' + self.findTotalProdQuantity(supplier.supplier.id);
                totalProdQuantity.setAttribute('class', 'hoverWindowButton')
                hoverWindowContainer.appendChild(totalProdQuantity);

                var supplierCartHover = document.createElement('div');
                supplierCartHover.setAttribute('class', 'hover-window-text');
                supplierCartHover.style.display = 'none';
                hoverWindowContainer.appendChild(supplierCartHover);

                var supplierCartDefText = document.createElement('p');
                if(cart[0].hasOwnProperty('supplier')){
                    //control if the supplier is already in the cart
                    var alreadyInCart = false;
                    cart.forEach(function (suppCart) {
                        if(suppCart.supplier.id === supplier.supplier.id){
                            alreadyInCart = true;
                            console.log(suppCart);
                            suppCart.products.forEach(function (prodCart) {
                                var prodDiv = document.createElement('div');
                                prodDiv.textContent = prodCart.product.name + ' x ' + prodCart.quantity;
                                supplierCartDefText.appendChild(prodDiv);
                            });
                        }
                    });
                    if(!alreadyInCart){
                        supplierCartDefText.textContent = 'nessun elemento nel carrello';
                    }
                }else {
                    supplierCartDefText.textContent = 'nessun elemento nel carrello';
                }
                supplierCartHover.appendChild(supplierCartDefText);

                totalProdQuantity.addEventListener('mouseover', () => {
                    supplierCartHover.style.display = 'block';
                }, false);

                totalProdQuantity.addEventListener('mouseleave', () => {
                    supplierCartHover.style.display = 'none';
                }, false);



                var totalProdPrice = document.createElement('p');
                totalProdPrice.textContent = 'Spesa parziale: ' + self.findTotalProdPrice(supplier.supplier.id) + ' €';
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
                                cart[i].products.push({
                                    product: product,
                                    quantity: parseInt(quantityInput.value),
                                    list_price: parseFloat(supplier.list_price),
                                    sell_price: parseFloat(supplier.sell_price)
                                });
                            }
                        }
                    }
                    if (!foundS) {
                        cart.push({
                            supplier: supplier.supplier,
                            products: [{
                                product: product,
                                quantity: parseInt(quantityInput.value),
                                list_price: parseFloat(supplier.list_price),
                                sell_price: parseFloat(supplier.sell_price)
                            }]
                        });
                    }

                    sessionStorage.setItem("cart", JSON.stringify(cart));
                    console.log(cart);
                    self.orchestrator.updateCart();
                    self.orchestrator.showCart();
                });

                infoSupplier.appendChild(addToCartForm);

                self.infoSupplierList.appendChild(infoSupplier);
            });

        };

        this.findTotalProdQuantity = function (sup) {
            var total = 0;
            //iterate the cart and find the supplier
            for (var i = 0; i < cart.length; i++) {
                if (cart[i].supplier.id === sup) {
                    //iterate the products and find the product
                    for (let j = 0; j < cart[i].products.length; j++) {
                        total += cart[i].products[j].quantity;
                    }
                }
            }
            return total;
        };

        this.findTotalProdPrice = function (sup) {
            var total = 0;
            //iterate the cart and find the supplier
            for (var i = 0; i < cart.length; i++) {
                if (cart[i].supplier.id === sup) {
                    //iterate the products and find the product
                    for (let j = 0; j < cart[i].products.length; j++) {
                        total += cart[i].products[j].quantity * cart[i].products[j].sell_price;
                    }
                }
            }
            return total.toFixed(2);
        };
    }

    function CartDisplay(options) {
        this.cartBox = options["cartBox"];
        this.cartList = options["cartList"];
        this.cartEmptyMessage = options["cartEmptyMessage"];
        this.cartSupplierName = options["cartSupplierName"];
        this.cartItems = options["cartItems"];
        this.cartTotalPrice = options["cartTotalPrice"];
        this.cartShipPrice = options["cartShipPrice"];
        this.orchestrator = options["orchestrator"];

        this.show = function () {
            this.cartBox.style.display = "block";
        };

        this.hide = function () {
            this.cartBox.style.display = "none";
        };


        this.update = function () {
            var self = this;
            var cartContainer = document.getElementById('cart');
            cartContainer.innerHTML = '';

            if (cart.length === 0) {
                self.cartList.style.display = "none";
                self.cartEmptyMessage.style.display = "block";
            } else {
                self.cartList.style.display = "block";
                self.cartEmptyMessage.style.display = "none";


                cart.forEach(function (cartSupplier) {
                    var supplierLi = document.createElement('li');
                    supplierLi.setAttribute('id', 'cart_supplier');

                    var supplierHeader = document.createElement('h4');
                    supplierHeader.innerHTML = 'Fornitore: <span id="cart_supplier_name">' + cartSupplier.supplier.name + '</span>';
                    supplierLi.appendChild(supplierHeader);

                    var itemList = document.createElement('ul');
                    itemList.setAttribute('id', 'cart_items');

                    cartSupplier.products.forEach(function (product) {
                        var itemLi = document.createElement('li');
                        itemLi.setAttribute('id', 'cart_item');

                        var itemName = document.createElement('p');
                        itemName.innerHTML = '<span id="cart_item_name">' + product.product.name + '</span>';
                        itemLi.appendChild(itemName);

                        var itemSellPrice = document.createElement('p');
                        itemSellPrice.innerHTML = 'Costo singolo: <span id="cart_item_sell_price">' + product.sell_price + '</span> €';
                        itemLi.appendChild(itemSellPrice);

                        var itemQuantity = document.createElement('p');
                        itemQuantity.innerHTML = 'Quantità: <span id="cart_item_quantity">' + product.quantity + '</span>';
                        itemLi.appendChild(itemQuantity);

                        var itemImage = document.createElement('img');
                        itemImage.setAttribute('id', 'cart_item_image');
                        itemImage.setAttribute('src', "data:image/jpeg;base64," + product.product.image);
                        itemImage.setAttribute('alt', '');
                        itemLi.appendChild(itemImage);

                        var removeForm = document.createElement('form');
                        removeForm.setAttribute('id', 'cart_item_remove');
                        removeForm.setAttribute('action', '');

                        var removeButton = document.createElement('input');
                        removeButton.setAttribute('type', 'button');
                        removeButton.setAttribute('value', 'Rimuovi');
                        removeForm.appendChild(removeButton);

                        removeButton.addEventListener('click', function () {
                            //iterate the cart and find the product to remove
                            for (var i = 0; i < cart.length; i++) {
                                if (cart[i].supplier.id === cartSupplier.supplier.id) {
                                    //iterate the products and find the product
                                    for (let j = 0; j < cart[i].products.length; j++) {
                                        if (cart[i].products[j].product.id === product.product.id) {
                                            cart[i].products.splice(j, 1);
                                            if (cart[i].products.length === 0) {
                                                cart.splice(i, 1);
                                                {

                                                    let cart = [];


                                                    // page components
                                                    let header, welcomeText, searchBar, lastSeenProd, searchList, productInfo, cartDisplay, orderDisplay,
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
                                                            this.orchesrator.showOrders();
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
                                                                totalProdQuantity.textContent = 'Prodotti già nel carrello: ' + self.findTotalProdQuantity(supplier.supplier.id);
                                                                infoSupplier.appendChild(totalProdQuantity);

                                                                var totalProdPrice = document.createElement('p');
                                                                totalProdPrice.textContent = 'Spesa parziale: ' + self.findTotalProdPrice(supplier.supplier.id) + ' €';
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
                                                                                cart[i].products.push({
                                                                                    product: product,
                                                                                    quantity: parseInt(quantityInput.value),
                                                                                    list_price: parseFloat(supplier.list_price),
                                                                                    sell_price: parseFloat(supplier.sell_price)
                                                                                });
                                                                            }
                                                                        }
                                                                    }
                                                                    if (!foundS) {
                                                                        cart.push({
                                                                            supplier: supplier.supplier,
                                                                            products: [{
                                                                                product: product,
                                                                                quantity: parseInt(quantityInput.value),
                                                                                list_price: parseFloat(supplier.list_price),
                                                                                sell_price: parseFloat(supplier.sell_price)
                                                                            }]
                                                                        });
                                                                    }

                                                                    sessionStorage.setItem("cart", JSON.stringify(cart));
                                                                    console.log(cart);
                                                                    self.orchestrator.updateCart();
                                                                    self.orchestrator.showCart();
                                                                });

                                                                infoSupplier.appendChild(addToCartForm);

                                                                self.infoSupplierList.appendChild(infoSupplier);
                                                            });

                                                        };

                                                        this.findTotalProdQuantity = function (sup) {
                                                            var total = 0;
                                                            //iterate the cart and find the supplier
                                                            for (var i = 0; i < cart.length; i++) {
                                                                if (cart[i].supplier.id === sup) {
                                                                    //iterate the products and find the product
                                                                    for (let j = 0; j < cart[i].products.length; j++) {
                                                                        total += cart[i].products[j].quantity;
                                                                    }
                                                                }
                                                            }
                                                            return total;
                                                        };

                                                        this.findTotalProdPrice = function (sup) {
                                                            var total = 0;
                                                            //iterate the cart and find the supplier
                                                            for (var i = 0; i < cart.length; i++) {
                                                                if (cart[i].supplier.id === sup) {
                                                                    //iterate the products and find the product
                                                                    for (let j = 0; j < cart[i].products.length; j++) {
                                                                        total += cart[i].products[j].quantity * cart[i].products[j].sell_price;
                                                                    }
                                                                }
                                                            }
                                                            return total.toFixed(2);
                                                        };
                                                    }

                                                    function CartDisplay(options) {
                                                        this.cartBox = options["cartBox"];
                                                        this.cartList = options["cartList"];
                                                        this.cartEmptyMessage = options["cartEmptyMessage"];
                                                        this.cartSupplierName = options["cartSupplierName"];
                                                        this.cartItems = options["cartItems"];
                                                        this.cartTotalPrice = options["cartTotalPrice"];
                                                        this.cartShipPrice = options["cartShipPrice"];
                                                        this.orchestrator = options["orchestrator"];

                                                        this.show = function () {
                                                            this.cartBox.style.display = "block";
                                                        };

                                                        this.hide = function () {
                                                            this.cartBox.style.display = "none";
                                                        };


                                                        this.update = function () {
                                                            var self = this;
                                                            var cartContainer = document.getElementById('cart');
                                                            cartContainer.innerHTML = '';

                                                            if (cart.length === 0) {
                                                                self.cartList.style.display = "none";
                                                                self.cartEmptyMessage.style.display = "block";
                                                            } else {
                                                                self.cartList.style.display = "block";
                                                                self.cartEmptyMessage.style.display = "none";


                                                                cart.forEach(function (cartSupplier) {
                                                                    var supplierLi = document.createElement('li');
                                                                    supplierLi.setAttribute('id', 'cart_supplier');

                                                                    var supplierHeader = document.createElement('h4');
                                                                    supplierHeader.innerHTML = 'Fornitore: <span id="cart_supplier_name">' + cartSupplier.supplier.name + '</span>';
                                                                    supplierLi.appendChild(supplierHeader);

                                                                    var itemList = document.createElement('ul');
                                                                    itemList.setAttribute('id', 'cart_items');

                                                                    cartSupplier.products.forEach(function (product) {
                                                                        var itemLi = document.createElement('li');
                                                                        itemLi.setAttribute('id', 'cart_item');

                                                                        var itemName = document.createElement('p');
                                                                        itemName.innerHTML = '<span id="cart_item_name">' + product.product.name + '</span>';
                                                                        itemLi.appendChild(itemName);

                                                                        var itemSellPrice = document.createElement('p');
                                                                        itemSellPrice.innerHTML = 'Costo singolo: <span id="cart_item_sell_price">' + product.sell_price + '</span> €';
                                                                        itemLi.appendChild(itemSellPrice);

                                                                        var itemQuantity = document.createElement('p');
                                                                        itemQuantity.innerHTML = 'Quantità: <span id="cart_item_quantity">' + product.quantity + '</span>';
                                                                        itemLi.appendChild(itemQuantity);

                                                                        var itemImage = document.createElement('img');
                                                                        itemImage.setAttribute('id', 'cart_item_image');
                                                                        itemImage.setAttribute('src', "data:image/jpeg;base64," + product.product.image);
                                                                        itemImage.setAttribute('alt', '');
                                                                        itemLi.appendChild(itemImage);

                                                                        var removeForm = document.createElement('form');
                                                                        removeForm.setAttribute('id', 'cart_item_remove');
                                                                        removeForm.setAttribute('action', '');

                                                                        var removeButton = document.createElement('input');
                                                                        removeButton.setAttribute('type', 'button');
                                                                        removeButton.setAttribute('value', 'Rimuovi');
                                                                        removeForm.appendChild(removeButton);

                                                                        removeButton.addEventListener('click', function () {
                                                                            //iterate the cart and find the product to remove
                                                                            for (var i = 0; i < cart.length; i++) {
                                                                                if (cart[i].supplier.id === cartSupplier.supplier.id) {
                                                                                    //iterate the products and find the product
                                                                                    for (let j = 0; j < cart[i].products.length; j++) {
                                                                                        if (cart[i].products[j].product.id === product.product.id) {
                                                                                            cart[i].products.splice(j, 1);
                                                                                            if (cart[i].products.length === 0) {
                                                                                                cart.splice(i, 1);
                                                                                            }
                                                                                            break;
                                                                                        }
                                                                                    }
                                                                                }
                                                                            }
                                                                            sessionStorage.setItem("cart", JSON.stringify(cart));
                                                                            self.orchestrator.updateCart();
                                                                        });

                                                                        itemLi.appendChild(removeForm);
                                                                        itemList.appendChild(itemLi);
                                                                    });

                                                                    supplierLi.appendChild(itemList);

                                                                    let total = 0;
                                                                    for (let prod of cartSupplier.products) {
                                                                        let currAmount = prod.quantity;
                                                                        let currPrice = parseFloat(prod.sell_price);
                                                                        let tempPrice = currPrice * currAmount;
                                                                        total += tempPrice;
                                                                    }

                                                                    var supplierTotalPrice = document.createElement('p');
                                                                    supplierTotalPrice.innerHTML = 'Totale fornitore: <span id="cart_total_price">' + total + '</span> €';
                                                                    supplierLi.appendChild(supplierTotalPrice);

                                                                    var shipPrice = 0;
                                                                    if (total >= cartSupplier.supplier.free_ship) {
                                                                        shipPrice = 0;
                                                                    } else {
                                                                        if (!cartSupplier.supplier.hasOwnProperty('shipPolicies')) {
                                                                            shipPrice = 0;
                                                                        } else {

                                                                            for (let policy of cartSupplier.supplier.shipPolicies) {
                                                                                if (policy.max === 0 && quantity >= policy.min) {
                                                                                    shipPrice = policy.price;
                                                                                    break;
                                                                                } else if (quantity >= policy.min && quantity <= policy.max) {
                                                                                    shipPrice = policy.price;
                                                                                    break;
                                                                                }
                                                                            }
                                                                        }
                                                                    }

                                                                    var supplierShipPrice = document.createElement('p');
                                                                    supplierShipPrice.innerHTML = 'Totale spedizione: <span id="cart_ship_price">' + shipPrice + '</span> €';
                                                                    supplierLi.appendChild(supplierShipPrice);

                                                                    var orderForm = document.createElement('form');
                                                                    orderForm.setAttribute('id', 'cart_supplier_order');
                                                                    orderForm.setAttribute('action', '');

                                                                    var orderButton = document.createElement('input');
                                                                    orderButton.setAttribute('type', 'button');
                                                                    orderButton.setAttribute('value', 'Ordina');
                                                                    orderForm.appendChild(orderButton);

                                                                    orderButton.addEventListener('click', function () {
                                                                        console.log("order button clicked");
                                                                        makeCallWithVariable("POST", 'OrderProducts', cartSupplier, function (req) {
                                                                            if (req.readyState === XMLHttpRequest.DONE) {
                                                                                var message = req.responseText;
                                                                                if (req.status === 200) {
                                                                                    console.log("product ordered");
                                                                                    //remove cartSupplier from cart
                                                                                    for (var i = 0; i < cart.length; i++) {
                                                                                        if (cart[i].supplier.id === cartSupplier.supplier.id) {
                                                                                            cart.splice(i, 1);
                                                                                            break;
                                                                                        }
                                                                                    }
                                                                                    sessionStorage.setItem("cart", JSON.stringify(cart));
                                                                                    self.orchestrator.reloadAndShowOrders();
                                                                                } else {
                                                                                    alert(message);
                                                                                }
                                                                            }
                                                                        });
                                                                    });

                                                                    supplierLi.appendChild(orderForm);

                                                                    cartContainer.appendChild(supplierLi);
                                                                });

                                                            }
                                                        };


                                                    }

                                                    function OrderDisplay(orderBox, orderTable, order) {
                                                        this.orderBox = orderBox;
                                                        this.orderTable = orderTable;
                                                        this.order = order

                                                        this.show = function () {
                                                            this.orderBox.style.display = "block";
                                                        }


                                                        this.hide = function () {
                                                            this.orderBox.style.display = "none";
                                                        }

                                                        this.update = function () {
                                                            makeCall("GET", 'GetOrders', null, function (req) {
                                                                if (req.readyState === XMLHttpRequest.DONE) {
                                                                    var message = req.responseText;
                                                                    if (req.status === 200) {
                                                                        var orders = JSON.parse(req.responseText);
                                                                        var orderTable = document.getElementById("order_table");
                                                                        //get Table Body
                                                                        var tableBody = orderTable.getElementsByTagName('tbody')[0];
                                                                        //clear table body
                                                                        tableBody.innerHTML = "";

                                                                        //delete all previsus rows
                                                                        while (tableBody.firstChild) {
                                                                            tableBody.removeChild(tableBody.firstChild);
                                                                        }

                                                                        orders.forEach(function (order) {
                                                                            var orderRow = document.createElement('tr');

                                                                            var orderId = document.createElement('td');
                                                                            orderId.innerText = order.id;
                                                                            orderRow.appendChild(orderId);

                                                                            var orderDate = document.createElement('td');
                                                                            orderDate.innerText = order.date;
                                                                            orderRow.appendChild(orderDate);

                                                                            var orderTotalPrice = document.createElement('td');
                                                                            orderTotalPrice.innerText = order.totalPrice;
                                                                            orderRow.appendChild(orderTotalPrice);

                                                                            var orderSupplier = document.createElement('td');
                                                                            orderSupplier.innerText = order.supplierName;
                                                                            orderRow.appendChild(orderSupplier);

                                                                            var orderAddress = document.createElement('td');
                                                                            orderAddress.innerText = order.addrStreet + ', ' + order.addrCap + ' ' + order.addrCity + ', ' + order.addrCountry;
                                                                            orderRow.appendChild(orderAddress);

                                                                            var orderProducts = document.createElement('td');
                                                                            var productList = document.createElement('ul');

                                                                            order.products.forEach(function (product) {
                                                                                var listItem = document.createElement('li');
                                                                                listItem.innerText = product.name + ' - ' + product.price + ' € x ' + product.quantity;
                                                                                productList.appendChild(listItem);
                                                                            });

                                                                            orderProducts.appendChild(productList);
                                                                            orderRow.appendChild(orderProducts);

                                                                            tableBody.appendChild(orderRow);
                                                                        });

                                                                    } else if (req.status === 204){
                                                                        document.getElementById("order_table").innerHTML = "Non hai ancora effettuato nessun ordine";
                                                                    } else if (req.status === 500) {
                                                                        document.getElementById("order_table").innerHTML = "Errore del server, riprova più tardi";
                                                                    }
                                                                }
                                                            });
                                                        }
                                                    }


                                                    function PageOrchestrator() {

                                                        this.start = function () {
                                                            cart = JSON.parse(sessionStorage.getItem("cart")) || [];
                                                            header = new Header({
                                                                "header": document.getElementById("header"),
                                                                "header_goToHome": document.getElementById("header_goToHome"),
                                                                "header_goToCart": document.getElementById("header_goToCart"),
                                                                "header_goToOrders": document.getElementById("header_goToOrders"),
                                                                "orchestrator": this
                                                            });
                                                            welcomeText = new WelcomeMessage(sessionStorage.getItem("name") + " " + sessionStorage.getItem("surname"), document.getElementById("welcome_message_box"), document.getElementById("id_username"));
                                                            searchBar = new SearchBar(document.getElementById("search_bar_box"), document.getElementById("search_form"), document.getElementById("search_bar"), document.getElementById("search_button"), document.getElementById("error_message"), this);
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
                                                            cartDisplay = new CartDisplay({
                                                                "cartBox": document.getElementById("cart_box"),
                                                                "cartEmptyMessage": document.getElementById("cart_empty_message"),
                                                                "cartList": document.getElementById("cart"),
                                                                "cartSupplierName": document.getElementById("cart_supplier_name"),
                                                                "cartItems": document.getElementById("cart_items"),
                                                                "cartTotalPrice": document.getElementById("cart_total_price"),
                                                                "cartShipPrice": document.getElementById("cart_ship_price"),
                                                                "orchestrator": this,
                                                            });
                                                            orderDisplay = new OrderDisplay(document.getElementById("order_box"), document.getElementById("order_table"), document.getElementById("order"));

                                                            welcomeText.show();
                                                            lastSeenProd.show();
                                                            searchBar.show();
                                                            searchList.hide();
                                                            productInfo.hide();
                                                            cartDisplay.update();
                                                            cartDisplay.hide();
                                                            orderDisplay.update();
                                                            orderDisplay.hide();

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
                                                            orderDisplay.hide();
                                                        }

                                                        this.displayProductInfo = function (product) {
                                                            welcomeText.hide();
                                                            lastSeenProd.hide();
                                                            searchBar.hide();
                                                            productInfo.show(product);
                                                            cartDisplay.hide();
                                                            orderDisplay.hide();
                                                        }

                                                        this.displaySearchResults = function (products, keyWord) {
                                                            welcomeText.hide();
                                                            lastSeenProd.hide();
                                                            searchBar.hide();
                                                            searchList.show(products, keyWord);
                                                            productInfo.hide();
                                                            cartDisplay.hide();
                                                            orderDisplay.hide();
                                                        }

                                                        this.showCart = function () {
                                                            welcomeText.hide();
                                                            lastSeenProd.hide();
                                                            searchBar.hide();
                                                            searchList.hide();
                                                            productInfo.hide();
                                                            cartDisplay.show();
                                                            orderDisplay.hide();

                                                        }

                                                        this.updateCart = function () {
                                                            cartDisplay.update()
                                                            this.showCart();
                                                        }

                                                        this.showOrders = function () {
                                                            welcomeText.hide();
                                                            lastSeenProd.hide();
                                                            searchBar.hide();
                                                            searchList.hide();
                                                            productInfo.hide();
                                                            cartDisplay.update();
                                                            cartDisplay.hide();
                                                            orderDisplay.show();
                                                        }

                                                        this.reloadAndShowOrders = function () {
                                                            orderDisplay.update();
                                                            this.showOrders();
                                                        }

                                                    }
                                                }
                                            }
                                            break;
                                        }
                                    }
                                }
                            }
                            sessionStorage.setItem("cart", JSON.stringify(cart));
                            self.orchestrator.updateCart();
                        });

                        itemLi.appendChild(removeForm);
                        itemList.appendChild(itemLi);
                    });

                    supplierLi.appendChild(itemList);

                    let total = 0;
                    for (let prod of cartSupplier.products) {
                        let currAmount = prod.quantity;
                        let currPrice = parseFloat(prod.sell_price);
                        let tempPrice = currPrice * currAmount;
                        total += tempPrice;
                    }

                    var supplierTotalPrice = document.createElement('p');
                    supplierTotalPrice.innerHTML = 'Totale fornitore: <span id="cart_total_price">' + total + '</span> €';
                    supplierLi.appendChild(supplierTotalPrice);

                    var shipPrice = 0;
                    if (total >= cartSupplier.supplier.free_ship) {
                        shipPrice = 0;
                    } else {
                        if (!cartSupplier.supplier.hasOwnProperty('shipPolicies')) {
                            shipPrice = 0;
                        } else {

                            for (let policy of cartSupplier.supplier.shipPolicies) {
                                if (policy.max === 0 && quantity >= policy.min) {
                                    shipPrice = policy.price;
                                    break;
                                } else if (quantity >= policy.min && quantity <= policy.max) {
                                    shipPrice = policy.price;
                                    break;
                                }
                            }
                        }
                    }

                    var supplierShipPrice = document.createElement('p');
                    supplierShipPrice.innerHTML = 'Totale spedizione: <span id="cart_ship_price">' + shipPrice + '</span> €';
                    supplierLi.appendChild(supplierShipPrice);

                    var orderForm = document.createElement('form');
                    orderForm.setAttribute('id', 'cart_supplier_order');
                    orderForm.setAttribute('action', '');

                    var orderButton = document.createElement('input');
                    orderButton.setAttribute('type', 'button');
                    orderButton.setAttribute('value', 'Ordina');
                    orderForm.appendChild(orderButton);

                    orderButton.addEventListener('click', function () {
                        console.log("order button clicked");
                        makeCallWithVariable("POST", 'OrderProducts', cartSupplier, function (req) {
                            if (req.readyState === XMLHttpRequest.DONE) {
                                var message = req.responseText;
                                if (req.status === 200) {
                                    console.log("product ordered");
                                    //remove cartSupplier from cart
                                    for (var i = 0; i < cart.length; i++) {
                                        if (cart[i].supplier.id === cartSupplier.supplier.id) {
                                            cart.splice(i, 1);
                                            break;
                                        }
                                    }
                                    sessionStorage.setItem("cart", JSON.stringify(cart));
                                    self.orchestrator.reloadAndShowOrders();
                                } else {
                                    alert(message);
                                }
                            }
                        });
                    });

                    supplierLi.appendChild(orderForm);

                    cartContainer.appendChild(supplierLi);
                });

            }
        };


    }

    function OrderDisplay(orderBox, orderTable, order) {
        this.orderBox = orderBox;
        this.orderTable = orderTable;
        this.order = order

        this.show = function () {
            this.orderBox.style.display = "block";
        }


        this.hide = function () {
            this.orderBox.style.display = "none";
        }

        this.update = function () {
            makeCall("GET", 'GetOrders', null, function (req) {
                if (req.readyState === XMLHttpRequest.DONE) {
                    var message = req.responseText;
                    if (req.status === 200) {
                        var orders = JSON.parse(req.responseText);
                        var orderTable = document.getElementById("order_table");
                        //get Table Body
                        var tableBody = orderTable.getElementsByTagName('tbody')[0];
                        //clear table body
                        tableBody.innerHTML = "";

                        //delete all previsus rows
                        while (tableBody.firstChild) {
                            tableBody.removeChild(tableBody.firstChild);
                        }

                        orders.forEach(function (order) {
                            var orderRow = document.createElement('tr');

                            var orderId = document.createElement('td');
                            orderId.innerText = order.id;
                            orderRow.appendChild(orderId);

                            var orderDate = document.createElement('td');
                            orderDate.innerText = order.date;
                            orderRow.appendChild(orderDate);

                            var orderTotalPrice = document.createElement('td');
                            orderTotalPrice.innerText = order.totalPrice;
                            orderRow.appendChild(orderTotalPrice);

                            var orderSupplier = document.createElement('td');
                            orderSupplier.innerText = order.supplierName;
                            orderRow.appendChild(orderSupplier);

                            var orderAddress = document.createElement('td');
                            orderAddress.innerText = order.addrStreet + ', ' + order.addrCap + ' ' + order.addrCity + ', ' + order.addrCountry;
                            orderRow.appendChild(orderAddress);

                            var orderProducts = document.createElement('td');
                            var productList = document.createElement('ul');

                            order.products.forEach(function (product) {
                                var listItem = document.createElement('li');
                                listItem.innerText = product.name + ' - ' + product.price + ' € x ' + product.quantity;
                                productList.appendChild(listItem);
                            });

                            orderProducts.appendChild(productList);
                            orderRow.appendChild(orderProducts);

                            tableBody.appendChild(orderRow);
                        });

                    } else if (req.status === 204){
                        document.getElementById("order_table").innerHTML = "Non hai ancora effettuato nessun ordine";
                    } else if (req.status === 500) {
                        document.getElementById("order_table").innerHTML = "Errore del server, riprova più tardi";
                    }
                }
            });
        }
    }


    function PageOrchestrator() {

        this.start = function () {
            cart = JSON.parse(sessionStorage.getItem("cart")) || [];
            header = new Header({
                "header": document.getElementById("header"),
                "header_goToHome": document.getElementById("header_goToHome"),
                "header_goToCart": document.getElementById("header_goToCart"),
                "header_goToOrders": document.getElementById("header_goToOrders"),
                "orchestrator": this
            });
            welcomeText = new WelcomeMessage(sessionStorage.getItem("name") + " " + sessionStorage.getItem("surname"), document.getElementById("welcome_message_box"), document.getElementById("id_username"));
            searchBar = new SearchBar(document.getElementById("search_bar_box"), document.getElementById("search_form"), document.getElementById("search_bar"), document.getElementById("search_button"), document.getElementById("error_message"), this);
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
            cartDisplay = new CartDisplay({
                "cartBox": document.getElementById("cart_box"),
                "cartEmptyMessage": document.getElementById("cart_empty_message"),
                "cartList": document.getElementById("cart"),
                "cartSupplierName": document.getElementById("cart_supplier_name"),
                "cartItems": document.getElementById("cart_items"),
                "cartTotalPrice": document.getElementById("cart_total_price"),
                "cartShipPrice": document.getElementById("cart_ship_price"),
                "orchestrator": this,
            });
            orderDisplay = new OrderDisplay(document.getElementById("order_box"), document.getElementById("order_table"), document.getElementById("order"));

            welcomeText.show();
            lastSeenProd.show();
            searchBar.show();
            searchList.hide();
            productInfo.hide();
            cartDisplay.update();
            cartDisplay.hide();
            orderDisplay.update();
            orderDisplay.hide();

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
            orderDisplay.hide();
        }

        this.displayProductInfo = function (product) {
            welcomeText.hide();
            lastSeenProd.hide();
            searchBar.hide();
            productInfo.show(product);
            cartDisplay.hide();
            orderDisplay.hide();
        }

        this.displaySearchResults = function (products, keyWord) {
            welcomeText.hide();
            lastSeenProd.hide();
            searchBar.hide();
            searchList.show(products, keyWord);
            productInfo.hide();
            cartDisplay.hide();
            orderDisplay.hide();
        }

        this.showCart = function () {
            welcomeText.hide();
            lastSeenProd.hide();
            searchBar.hide();
            searchList.hide();
            productInfo.hide();
            cartDisplay.show();
            orderDisplay.hide();

        }

        this.updateCart = function () {
            cartDisplay.update()
            this.showCart();
        }

        this.showOrders = function () {
            welcomeText.hide();
            lastSeenProd.hide();
            searchBar.hide();
            searchList.hide();
            productInfo.hide();
            cartDisplay.update();
            cartDisplay.hide();
            orderDisplay.show();
        }

        this.reloadAndShowOrders = function () {
            orderDisplay.update();
            this.showOrders();
        }

    }
}
