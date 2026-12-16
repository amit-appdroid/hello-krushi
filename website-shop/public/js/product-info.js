var CURRENT_PAGE = 'PRODUCTINFO';

var isLoggedIn = localStorage.getItem("isLoggedIn");
var endUserDocumentId = localStorage.getItem("endUserDocumentId");

var ViewProductDocID = queryParams.product_id;
var QUANTITY = queryParams.quantity;

var ua = navigator.userAgent.toLowerCase();
var isMobile = ua.indexOf("mobile") > -1;

var ProductType = '';
var userShopDocumentId = '';

var QUERY_SHOP_INFO = firebase.firestore().collection('Shops');
var QUERY_SHOP_PRODUCTS = firebase.firestore().collection('ECommerce');



$(document).ready(function () {
    console.log(isMobile)
    console.log(productCollection)

    if (!ViewProductDocID) {
        Swal.fire('Please check your URL.', 'The product ID is missing..', "warning");
        return;
    }

    QUERY_SHOP_INFO.doc(userShopAuthId).get().then((doc) => {
        $("#renderproductinfodata").empty();
        userShopDocumentId = doc.id;
        document.querySelector('.shop_name').innerHTML = doc.data().shopName;
        // document.getElementById('ogShopName').setAttribute('content', doc.data().shopName);
        document.getElementById('renderShopLogo').src = doc.data().shopLogo;

    }).then(() => {
        console.log(userShopDocumentId);
        QUERY_SHOP_INFO = QUERY_SHOP_INFO.doc(userShopDocumentId);
        renderContactUs(QUERY_SHOP_INFO);
        renderProductsInfoData();
    })
});

function renderContactUs(query) {
    query.get().then((doc) => {
        if (doc.exists) {
            renderFunctionUrl(doc.data().facebook || '', doc.data().instagram || '', doc.data().youtube || '');
            $("#footer-contact-info").html(`
                <div>${doc.data().address || doc.data().location}</div>
                <div>${doc.data().contactNumber}</div>
                <div>${doc.data().email}</div>
            `)
        } else {
            console.log("NTG");
        }
    })
}

function increaseCountOne(action, id) {
    var value = parseInt(document.getElementById(`addToCartCountOne-${id}`).value);
    var newValue;

    if (action === 'plus') {
        newValue = value + 1;
        document.getElementById("countMinus").disabled = false;
    } else if (action === 'minus' && value > 1) {
        newValue = value - 1;
        if (newValue === 1) {
            document.getElementById("countMinus").disabled = false;
        }
    } else {
        document.getElementById("countMinus").disabled = true;
        return;
    }

    document.getElementById(`addToCartCountOne-${id}`).value = newValue;
}

// function renderProductsInfo(productQuery) {
//     productQuery.doc(ViewProductDocID).get().then((doc) => {
//         console.log(doc.data());
//         document.getElementById('renderProductName').innerText = doc.data().title;

//         const ProductImages = doc.data().images ? doc.data().images.map((img, index) => {
//             return `<div class="mx-1">
//                         <img style="width:100px; height: 100px; " class="card-img-top rounded-3"
//                             src="${img}"
//                             alt="">
//                     </div>`;
//         }).join(' ') : '';

//         $("#renderProduct-view").html(`
//         <div class="col-12 col-xl-6 col-lg-6 col-md-6 col-sm-12">
//             <div id="render-product-view-descktop" class="card border-0 card-product-view shadow-none rounded-0">
//                 <img id="product-img-preview" class="card-img-top rounded-0"
//                     src="${doc.data().images[0]}" alt="">
//                 <div class="card-body">
//                     <div class="d-flex align-items-center justify-content-start">
//                         ${ProductImages}
//                     </div>
//                 </div>
//             </div>
//             <div id="render-product-view-mobile" class="card border-0 card-product-view shadow-none rounded-0" >
//                 <div id="data_${doc.id}" class="carousel slide" data-ride="carousel">
//                     <ol class="carousel-indicators">
//                         ${doc.data().images.map((img, index) => `
//                             <li data-target="#data_${doc.id}" data-slide-to="${index}" class="${index === 0 ? 'active' : ''}"></li>
//                         `).join('')}
//                     </ol>
//                     <div class="carousel-inner">
//                         ${doc.data().images.map((img, index) => `
//                             <div class="carousel-item ${index === 0 ? 'active' : ''}" data-interval="${index === 0 ? '3000' : '1000'}">
//                                 <img src="${img}" class="card-img-top rounded-0 d-block " alt="${index}">
//                             </div>
//                         `).join('')}
//                     </div>
//                 </div>
//             </div>
//         </div>
//         <div class="col-12 col-xl-6 col-lg-6 col-md-6 col-sm-12">
//             <div class="card rounded-0 shadow-none border-0">
//                 <div class="product-desc-view">
//                     <div class="product-desc-name">
//                         <h3>${doc.data().title}</h3>
//                         <div class="mb-3">
//                             <strong style="font-size: 15px;">Type : </strong><span>${doc.data().category}</span>
//                         </div>
//                         <div class="mb-4" style="font-size: 20px;">
//                             <span class="mx-2" style="color: red; text-decoration: line-through;">₹ ${doc.data().price}.00</span>
//                             <span class="text-success">₹ ${doc.data().discountPrice}.00</span>
//                             <sup style="font-size: 12px;">(${doc.data().discount}% Off)</sup>
//                         </div>
//                     </div>
//                     <div class="mb-4">
//                         <h6 class="mb-3">PRODUCT DESCRIPTION</h6>
//                         <h6 class="mb-3">Fresh Milk is only available in Pune. Orders processed outside of
//                             Pune will either be cancelled or given a credit note for grocery items.</h6>
//                         <div class="mb-3">${doc.data().description}</div>
//                     </div>
//                     <div class="mb-4">
//                         <div class="input-group w-50">
//                             <button id="countMinus"
//                                 class="btn btn-white border-success btn-lg rounded-0 shadow-none" disabled
//                                 type="button" onclick="increaseCountOne('minus', '${doc.id}')">
//                                 <i class="fas fa-minus"></i>
//                             </button>
//                             <input id="addToCartCountOne-${doc.id}"
//                                 class="form-control text-center border-success form-control-lg rounded-0 shadow-none"
//                                 type="text" value="1" />
//                             <button id="countPlus"
//                                 class="btn btn-white border-success btn-lg rounded-0 shadow-none"
//                                 type="button" onclick="increaseCountOne('plus', '${doc.id}' )">
//                                 <i class="fas fa-plus"></i>
//                             </button>
//                         </div>
//                     </div>
//                     <div class="mb-4">
//                         <button type="button" id="addtocart-${doc.id}" onclick="clickToAddCartFromEnd('${doc.id}')" class="btn btn-warning border-0 shadow-none rounded-0 btn-lg">
//                             ADD TO CART <i class="fa-solid fa-cart-plus fa-lg mx-2"></i>
//                         </button>
//                     </div>
//                 </div>
//             </div>
//         </div>
//         `);
//     })
//     $('.carousel').carousel({
//         interval: 2000 // Adjust interval as needed
//     });
// }


function showButtons(card, docId) {
    console.log(docId)
    document.getElementById(`${docId}-image-0`).classList.add('d-none');
    document.getElementById(`${docId}-image-1`).classList.remove('d-none');
}

function hideButtons(card, docId) {
    document.getElementById(`${docId}-image-0`).classList.remove('d-none');
    document.getElementById(`${docId}-image-1`).classList.add('d-none');
}

function ScrollMoveTowards(scrollAmount) {
    document.querySelector('.scroll-product-images').scrollBy({ left: scrollAmount, behavior: 'smooth' });
};

function clicktogetfullinfoOfproduct(docid) {
    console.log(docid);
    window.location.href = `./product-info.html?shop_id=${userShopAuthId}/product_id=${docid}`;
}

var ImageCollection = [];


function renderProductsInfoData() {
    document.getElementById('renderNoRrelatedData').classList.add('d-none');
    document.getElementById('loadingMoreOption').classList.remove('d-none');
    document.getElementById('renderProductDescription').classList.add('d-none');
    ImageCollection = [];
    firebase.firestore().collection('ECommerce').doc(ViewProductDocID).get().then((doc) => {
        const data = doc.data();
        var ua = navigator.userAgent.toLowerCase();
        var isMobile = ua.indexOf("mobile") > -1;
        // Set product name
        ImageCollection = data.images ? data.images : [data.image];


        document.title = doc.data().title;

        const ImageCOll = !data.images ? [data.image] : data.images;
        // document.title = `${doc.data().title.toUpperCase()}`;
        document.getElementById('renderProductName').innerText = data.title;

        var URLPATHTEXT = `https://store.hellokrushi.com/product-info.html?shop_id=${userShopAuthId}/product_id=${doc.id}`;
        document.getElementById('CopyURLShare').value = URLPATHTEXT;

        document.getElementById('FACEBOOKURLPATH').href = `http://www.facebook.com/sharer/sharer.php?u=${encodeURIComponent(URLPATHTEXT)}&p=${ImageCOll[0]}&t=Buy ${doc.data().title} | HELLO KRUSHI`;


        if (isMobile) {
            document.getElementById('WHATSAPPURLPATH').href = ` https://api.whatsapp.com/send?text=*Take a look on product:* ${URLPATHTEXT}`;
        } else {
            document.getElementById('WHATSAPPURLPATH').href = `https://web.whatsapp.com/send?text=*Take a look on product:* ${URLPATHTEXT}`;
        }


        // Generate product images HTML
        const ProductImages = ImageCOll ? ImageCOll.map((img, index) => {
            return `<div class="mx-1">
                        <img style="cursor: pointer; width: 100px; height: 100px;" id="currentImage-${doc.id}-${index}" class="card-img-top ${index === 0 ? 'on-preview-active' : ''} rounded-3"
                            src="${img}" alt="" onclick="clickToChangeImage(${index}, '${doc.id}')">
                    </div>`;
        }).join(' ') : '';

        var thisIdAddedToCart = false;
        if (productCollection.length > 0) {
            const indexOfProduct = productCollection.findIndex(item => Object.keys(item)[0] === doc.id);
            if (indexOfProduct !== -1) {
                // console.log("Index of", docId, ":", indexOfProduct);
                thisIdAddedToCart = true;
            }
        }
        // Render product view
        $("#renderProduct-view").html(`
        <div class="col-12 col-xl-6 col-lg-6 col-md-6 col-sm-12">
            <div id="render-product-view-descktop" class="card  position-relative border-0 card-product-view shadow-none rounded-0">
                <img id="product-img-preview-${doc.id}" class="card-img-top rounded-0"
                    src="${ImageCOll[0]}" alt="">
                    <div style="position: absolute; top: 0px; right: 0px;">
                        <button class="btn btn-danger btn-sm border-0 shadow-none rounded-0" type="button"
                        id="modalShareButtons" data-bs-toggle="modal" data-bs-target="#modalShare">
                            <i class="fa-solid fas fa-share fa-lg p-1"></i> Share
                        </button>
                    </div>
                <div class="card-body position-relative">
                    <div style="position: absolute; top: 40%; left: 0;" >
                        <button type="button" onclick="ScrollMoveTowards(-250)" class="btn btn-sm btn-light border-success shadow-lg rounded-2">
                            <i class="fas fa-angle-left fa-lg"></i>
                        </button>
                    </div>
                    <div style="position: absolute; top: 40%; right: 0;" >
                        <button type="button" onclick="ScrollMoveTowards(250)" class="btn btn-sm btn-light border-success shadow-lg rounded-2">
                            <i class="fas fa-angle-right fa-lg"></i>
                        </button>
                    </div>
                    <div class="scroll-product-images d-flex align-items-center justify-content-start">
                        ${ProductImages}
                    </div>
                </div>
            </div>
            <div id="render-product-view-mobile" class="card border-0 card-product-view shadow-none rounded-0" >
                <div id="carouselExampleAutoplaying-${doc.id}" class="carousel slide" data-bs-ride="carousel">
                    <div class="carousel-indicators" style="position: absolute; botton: 10px; right: 10px;"> 
                        ${ImageCOll.map((img, index) => `
                        <div style="width: 10px; height: 10px; background-color: green; border-radius: 100%;" data-bs-target="#carouselExampleAutoplaying-${doc.id}" data-bs-slide-to="${index}" class="${index === 0 ? 'active' : ''}" aria-current="${index === 0 ? true : ''}" aria-label="Slide ${index + 1}"></div>
                        `).join('')}
                    </div>
                    <div class="carousel-inner position-relative"> 
                        ${ImageCOll.map((img, index) => ` 
                            <div class="carousel-item ${index === 0 ? 'active' : ''}">
                                <img src="${img}" class="d-block w-100" alt="${index} slide image">
                            </div>
                        `).join('')}     
                        <div style="position: absolute; top: 0px; right: 0px;">
                            <button class="btn btn-danger btn-sm border-0 shadow-none rounded-0" type="button"
                            id="modalShareButtons" data-bs-toggle="modal" data-bs-target="#modalShare">
                                <i class="fa-solid fas fa-share fa-lg p-1"></i> Share
                            </button>
                        </div>                   
                    </div>
                </div>        
            </div>
        </div>
        <div class="col-12 col-xl-6 col-lg-6 col-md-6 col-sm-12">
            <div class="card rounded-0 shadow-none border-0">
                <div class="product-desc-view">
                    <div class="product-desc-name text-center">
                        <h3 class="product-name-trucut" style="font-size: 20px; font-weight: bold;" >${data.title}</h3>
                        <div class="mb-3">
                            <strong style="font-size: 15px;">Type:</strong><span class="mx-2">${data.category}</span>
                        </div>
                        <div class="mb-4" style="font-size: 20px;">
                            <span class="mx-2 ${data.discount === 0 ? 'd-none' : ''}" style="color: red; text-decoration: line-through;">₹ ${data.price ? data.price : 0}.00</span>
                            <span class="text-success">₹ ${data.discountPrice ? data.discountPrice : 0}.00</span>
                            <sup style="font-size: 12px;">(${data.discount}% Off)</sup>
                        </div>
                    </div>
                    <div class="mb-4">
                        <h6 class="mb-3">PRODUCT DESCRIPTION</h6>
                        <div class="mb-3">${data.description}</div>
                    </div>
                    <div class="mb-4">
                        <div class="input-group w-50">
                            <button id="countMinus" ${QUANTITY ? "" : "disabled"}
                                class="btn btn-white border-success btn-lg rounded-0 shadow-none"
                                type="button" onclick="increaseCountOne('minus', '${doc.id}')">
                                <i class="fas fa-minus"></i>
                            </button>
                            <input id="addToCartCountOne-${doc.id}"
                                class="form-control text-center border-success form-control-lg rounded-0 shadow-none"
                                type="text" value="${QUANTITY || '1'}" />
                            <button id="countPlus"
                                class="btn btn-white border-success btn-lg rounded-0 shadow-none"
                                type="button" onclick="increaseCountOne('plus', '${doc.id}')">
                                <i class="fas fa-plus"></i>
                            </button>
                        </div>
                    </div>
                    <div class="mb-4" id="updateCartOptionSingle-${doc.id}">
                        <button type="button" ${thisIdAddedToCart === false ? `id="addtocartOne-${doc.id}" onclick="clickToAddCartFromEndOne('${doc.id}')"` : `id="removefromcartOne-${doc.id}" onclick="clickToRemoveCartFromEndOne('${doc.id}')"`}
                            class="btn btn-warning border-0 shadow-none rounded-0 btn-lg mb-1">
                            ${thisIdAddedToCart === false ? 'ADD TO CART <i class="fa-solid fa-cart-plus fa-lg mx-2"></i>' : '<i class="fa-solid fa-xmark fa-lg mx-2"></i> ADDED '}
                        </button>
                        <button type="button" id="clickToBuyThisProduct" class="btn btn-success border-0 shadow-sm rounded-2 btn-lg mb-1" > Buy Now <i class="fas fa-arrow-right mx-2"></i> </button>
                        <div style="font-size: 15px; font-weight: bold;" class="mt-2 mb-2">Get Best Price</div>
                        <button type="button" id="getWhatappLink" class="btn btn-warning border-0 rounded-5 btn-sm px-5 shadow-none"> <span>Call Now, WhatsApp</span><i class="fas fa-arrow-right ps-2"></i></button>
                    </div>
                    .
                </div>
            </div>
        </div>
        `);

        // Initialize carousel
        $('.carousel').carousel({
            interval: 5000 // Adjust interval as needed
        });

        $("#getWhatappLink").on("click", () => {
            const message = `I saw your “ ${data.title} ” Advertisement on Hello Krushi App. Please share more details. ${URLPATHTEXT}\nProduct Name: ${data.title}\nProduct Category: ${data.category}\nImage: ${ImageCOll[0]}`;
            // const number = formatPhoneNumber(data.contactPersonNumber);
            const number = "9849427393";
            if (isMobile) {
                window.open(`https://wa.me/${number}?text=${encodeURIComponent(message)}`);
            } else {
                window.open(`https://wa.me/${number}?text=${encodeURIComponent(message)}`);
            }

            // if (isMobile) {
            //     window.open(`https://api.whatsapp.com/send?text=I saw your “ ${data.title} ” Advertisement on Hello Krushi App. Please share more details.${URLPATHTEXT}`);
            // } else {
            //     window.open(`https://web.whatsapp.com/send?text=I saw your “ ${data.title} ” Advertisement on Hello Krushi App. Please share more details.${URLPATHTEXT}`);
            // }

        })

        $("#clickToBuyThisProduct").on('click', function () {
            $(this).html('Buy Now <i class="fas fa-spinner mx-2"></i>');
            if (isLoggedIn) {
                console.log('go to checkout page...');
                $(this).html('Buy Now <i class="fas fa-arrow-right mx-2"></i>');

                localStorage.setItem("BuySingleProduct", JSON.stringify([{
                    isPresent: true,
                    productId: doc.id,
                    shopId: userShopDocumentId,
                    cartquantity: document.getElementById(`addToCartCountOne-${doc.id}`).value,
                    images: doc.data().images ? doc.data().images : [doc.data().image],
                    name: doc.data().title,
                    discount: doc.data().discount,
                    description: doc.data().description,
                    price: doc.data().price,
                    discountPrice: doc.data().discountPrice,
                    shopauthId: userShopAuthId,
                    endUserDocId: endUserDocumentId || ''
                }]));

                window.location.href = `./checkout.html?shop_id=${userShopAuthId}`;
            } else {
                $(this).html('Buy Now <i class="fas fa-arrow-right mx-2"></i>');
                // $("#offcanvasCartData").offcanvas('hide');
                $("#modal-login").modal('show');
            }
        })


        return doc.data().category;
    }).then((ProductType) => {
        document.getElementById('loadingMoreOption').classList.add('d-none');
        document.getElementById('renderProductDescription').classList.remove('d-none');
        $("#renderproductinfodataOne").empty();
        firebase.firestore().collection('ECommerce').where('shopID', '==', userShopAuthId).where('category', '==', ProductType).limit(4).get().then((querySnapshot) => {
            if (querySnapshot.size === 0) {
                console.log("No Products Found!");
                document.getElementById('renderNoRrelatedData').classList.add('d-none');
                return;
            }
            querySnapshot.forEach((doc) => {
                if (querySnapshot.size === 1) {
                    document.getElementById('renderNoRrelatedData').classList.add('d-none');
                } else {
                    document.getElementById('renderNoRrelatedData').classList.remove('d-none');
                    if (ViewProductDocID !== doc.id) {
                        renderProductsInfo(doc.id, doc.data());
                    }
                }
            })
        })
    })
}

function formatPhoneNumber(phoneNumber) {
    if (!phoneNumber.startsWith("+91")) {
        return "+91" + phoneNumber;
    }
    return phoneNumber;
}

function clickToRemoveCartFromEndOne(docId) {

    if (productCollection.length > 0) {
        document.getElementById(`removefromcartOne-${docId}`).innerHTML = '<i class="fas fa-spinner fa-spin"></i>';
        const indexOfProduct = productCollection.findIndex(item => Object.keys(item)[0] === docId);
        if (indexOfProduct !== -1) {
            console.log("Index of", docId, ":", indexOfProduct);
            productCollection.splice(indexOfProduct, 1);

            localStorage.setItem('productCollectionName', JSON.stringify(userShopAuthId));
            renderIsLoggedIn(isLoggedIn);

            document.getElementById(`removefromcartOne-${docId}`).innerHTML = 'ADD TO CART';
            $(`#updateCartOptionSingle-${docId}`).empty();
            $(`#updateCartOptionSingle-${docId}`).append(`
            <button type="button" id="addtocartOne-${docId}" onclick="clickToAddCartFromEndOne('${docId}')"  class="btn btn-warning border-0 shadow-sm rounded-0">
            ADD TO CART <i class="fa-solid fa-cart-plus fa-lg mx-2"></i>
            </button>
          `);
        }
    }
}

function clickToChangeImage(index, id) {
    ImageCollection.forEach((img, inx) => {
        document.getElementById(`currentImage-${id}-${inx}`).classList.remove('on-preview-active');
        if (inx === index) {
            document.getElementById(`product-img-preview-${id}`).src = img;
        }
    })

    document.getElementById(`currentImage-${id}-${index}`).classList.add('on-preview-active');
}

function renderProductsInfo(docId, data) {
    // console.log(docId, data)
    var thisIdAddedToCart = false;
    if (productCollection.length > 0) {
        const indexOfProduct = productCollection.findIndex(item => Object.keys(item)[0] === docId);
        if (indexOfProduct !== -1) {
            // console.log("Index of", docId, ":", indexOfProduct);
            thisIdAddedToCart = true;
        }
    }

    const ImageCOll = !data.images ? [data.image] : data.images;

    $("#renderproductinfodataOne").append(`
        <div class="col-6 col-xl-3 col-lg-3 col-md-6 col-sm-6 ${ImageCOll ? '' : 'd-none'}" >
            <div id="${docId}-productinfo" class="card card-product rounded-0 position-relative" style="cursor: pointer;">
                <div style="position: absolute; top: -4px; right: 0;">
                    <span class="badge bg-success ${data.discount === 0 ? 'd-none' : ''} rounded-0 shadow-none border-0" disabled>
                        ${data.discount}% Off
                    </span>
                </div>
                <div class="product-image-res" onclick="clicktogetfullinfoOfproduct('${docId}')" onmouseover="showButtons( this, '${docId}' )" onmouseout="hideButtons( this, '${docId}' )">
                    <img id="${docId}-image-0" style="width: 100%; height: 250px; object-fit: contain;"  class="${docId}-image-0 card-img-top"
                        src="${ImageCOll[0]}" alt="">
                    <img id="${docId}-image-1" style="width: 100%; height: 250px; object-fit: contain;" class="${docId}-image-1 d-none card-img-top"
                        src="${ImageCOll[1] ? ImageCOll[1] : ImageCOll[0]}"
                        alt="">
                </div>
                <div class="card-body text-center">
                    <h6 onclick="clicktogetfullinfoOfproduct('${docId}')" class="product-name-trucut" >${data.title}</h6>
                    <h6 onclick="clicktogetfullinfoOfproduct('${docId}')" ><span class="${data.discount === 0 ? 'd-none' : ''}" style="font-size: 12px; text-decoration: line-through;">₹ ${data.price ? data.price : 0}</span>
                        <span style="font-size: 13px; font-weight: 700;"><span class="${data.discount === 0 ? 'd-none' : ''}"> From</span> ₹ ${data.nextPrice ? data.nextPrice : 0}</span>
                    </h6>
                    <div class="mt-3" id="updateCartOption-${docId}">
                        <button type="button" ${thisIdAddedToCart === false ? `id="addtocart-${docId}" onclick="clickToAddCartFromEnd('${docId}')"` : `id="removefromcart-${docId}" onclick="clickToRemoveCartFromEnd('${docId}')"`} class="btn btn-warning border-0 shadow-sm rounded-0">
                            ${thisIdAddedToCart ? 'ADDED' : 'ADD TO CART'}
                        </button>
                    </div>
                </div>
            </div>
        </div>
    `);
}

var itemsAddIntoColl = {};

function clickToAddCartFromEndOne(docId) {

    itemsAddIntoColl = {};

    document.getElementById(`addtocartOne-${docId}`).innerHTML = '<i class="fas fa-spinner fa-spin"></i>';

    console.log(document.getElementById(`addToCartCountOne-${docId}`).value);

    firebase.firestore().collection('ECommerce').doc(docId).get().then((doc) => {

        if (!doc.exists) {
            alert("No data available..");
            document.getElementById(`addtocartOne-${docId}`).innerHTML = 'ADD TO CART';
        } else {

            itemsAddIntoColl[docId] = {
                isPresent: true,
                productId: docId,
                shopId: userShopDocumentId,
                cartquantity: Number(document.getElementById(`addToCartCountOne-${docId}`).value),
                images: doc.data().images ? doc.data().images : [doc.data().image],
                name: doc.data().title,
                description: doc.data().description,
                discount: doc.data().discount,
                price: doc.data().price,
                discountPrice: doc.data().discountPrice,
                shopauthId: userShopAuthId,
                endUserDocId: endUserDocumentId || ''
            }

            var existingProductIndex = productCollection.findIndex(item => Object.keys(item)[0] === docId);

            if (existingProductIndex !== -1) {
                productCollection[existingProductIndex][docId].cartquantity = Number(document.getElementById(`addToCartCountOne-${docId}`).value);
            } else {
                productCollection.push(itemsAddIntoColl);
            }

            console.log(productCollection);
        }
    }).then(() => {

        localStorage.setItem(`productCollection${userShopAuthId}`, JSON.stringify(productCollection));
        localStorage.setItem('productCollectionName', JSON.stringify(userShopAuthId));

        renderIsLoggedIn(isLoggedIn);

        document.getElementById(`addtocartOne-${docId}`).innerHTML = 'ADD TO CART <i class="fa-solid fa-cart-plus fa-lg mx-2"></i>';

        $(`#updateCartOptionSingle-${docId}`).html(`
            <button type="button" id="removefromcartOne-${docId}" onclick="clickToRemoveCartFromEndOne('${docId}')" class="btn btn-warning border-0 shadow-sm rounded-0">
                <i class="fa-solid fa-xmark fa-lg mx-2"></i> ADDED
            </button>
        `);
    })

}


function ClickToCopyToShare(CopyURLShare, id) {
    console.log(CopyURLShare, id);
    document.getElementById(id).innerHTML = '<i class="fa fa-check fa-sm mx-1" ></i> Copied';
    var URLPATH = document.getElementById(CopyURLShare).value;
    setTimeout(() => {
        navigator.clipboard.writeText(URLPATH)
        document.getElementById(id).innerHTML = '<i class="fa fa-copy fa-sm mx-1" ></i> Copy';
    }, 1000);
}


function ShareYourProduct(id) {
    console.log(document.getElementById(id).href)
}