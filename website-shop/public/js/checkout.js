

var isLoggedIn = localStorage.getItem("isLoggedIn");
var endUserDocumentId = localStorage.getItem("endUserDocumentId");
var BuySingleProduct = JSON.parse(localStorage.getItem("BuySingleProduct"));

// console.log(BuySingleProduct);

console.log(isLoggedIn, endUserDocumentId);
console.log(userShopAuthId)
var storeOwnerInfoDocID = '';

var PriceSubTotal = 0;

var LeaduserAdded = false;
var SHOPOWNERWHATSAPPNUMBER = '';
var whatsappURL = '';
var QUERY_SHOP_INFO = firebase.firestore().collection('Shops');
$(document).ready(function () {
    document.getElementById('renderLogOutUser').classList.add('d-none');

    var UpdateLead = firebase.firestore().collection('EndUsersInfo');
    UpdateLead.doc(endUserDocumentId).get().then((doc) => {
        if (doc.exists) {
            console.log("Added");
            var COntaxtNumber = doc.data().contact;
            console.log(COntaxtNumber.split('').length)
            if (COntaxtNumber.split('').length === 10) {
                COntaxtNumber = `+91` + COntaxtNumber
                console.log(COntaxtNumber);
            } else {
                console.log(COntaxtNumber);
            }
            document.getElementById('leadUserName').value = doc.data().username;
            document.getElementById('leadUserEmail').value = doc.data().email;
            document.getElementById('leadUsercontactNumber').value = COntaxtNumber || '+91';
        } else {
            console.log("NTG");
        }
    }).then(() => {
        $('#renderProductCheckColl').empty();
        if (BuySingleProduct) {
            console.log(BuySingleProduct[0].productId);
            renderProductCheckOutSingle(BuySingleProduct)
        } else {
            console.log(BuySingleProduct + ' ' + 'BuySingleProduct');
            renderProductCheckOut();
        }
        QUERY_SHOP_INFO.doc(userShopAuthId).get().then((doc) => {
            $("#renderproductinfodata").empty();
            userShopDocumentId = doc.id;
            document.querySelector('.shop_name').innerHTML = doc.data().shopName;
            SHOPOWNERWHATSAPPNUMBER = doc.data().whatsAppNumber;
            console.log(SHOPOWNERWHATSAPPNUMBER);

            if (SHOPOWNERWHATSAPPNUMBER.split('').length === 10) {
                SHOPOWNERWHATSAPPNUMBER = 91 + SHOPOWNERWHATSAPPNUMBER
                console.log(SHOPOWNERWHATSAPPNUMBER);
            } else {
                console.log(SHOPOWNERWHATSAPPNUMBER);
            }

            whatsappURL = `whatsapp://send?phone=${encodeURIComponent(SHOPOWNERWHATSAPPNUMBER)}&text=*Successfully..! You're added as lead user for this Shop :* *Shop Name :* ${doc.data().shopName} *Shop Number :* ${doc.data().whatsAppNumber}`;
            document.getElementById('renderShopLogo').src = doc.data().shopLogo;
        }).then(() => {
            QUERY_SHOP_INFO = QUERY_SHOP_INFO.doc(userShopDocumentId);
            renderContactUs(QUERY_SHOP_INFO);
        })
    })
})

function validatePhoneNumber(phoneNumber) {

    const phonePattern = /^\+91\d{10}$/;

    if (!phonePattern.test(phoneNumber)) {
        // Check if the phone number is not in the correct format
        document.getElementById('changeError').innerHTML = 'Please make sure the phone number is in the format +91XXXXXXXXXX (10 digits after +91).';
        return false;
    } else {
        // Phone number is valid
        document.getElementById('changeError').innerHTML = '';
        return phonePattern.test(phoneNumber);
    }

}


var ua = navigator.userAgent.toLowerCase();
var isMobile = ua.indexOf("mobile") > -1;

console.log(isMobile);

function renderContactUs(query) {
    query.get().then((doc) => {
        if (doc.exists) {
            console.log(doc.data());
            renderFunctionUrl(doc.data().facebook || '', doc.data().instagram || '', doc.data().youtube || '');
            // document.getElementById('Shoplocation').innerHTML = `${doc.data().location}`;
            // document.getElementById('ShopContactNumber').innerHTML = `${doc.data().contactNumber}`;
            // document.getElementById('ShopEmailAddress').innerHTML = `${doc.data().email}`;
            $("#footer-contact-info").html(`
                <div>${doc.data().location}</div>
                <div>${doc.data().contactNumber}</div>
                <div>${doc.data().email}</div>
            `)
        } else {
            console.log("NTG");
        }
    })
}

var CollectionToSend = [];


function renderProductCheckOutSingle() {

    PriceSubTotal = 0;

    if (BuySingleProduct.length <= 0) {
        console.log("No cart");
        window.location.href = `./index.html?shop_id=${userShopAuthId}`;
    }

    $('#renderProductCheckColl').empty();
    BuySingleProduct.forEach((data, index) => {
        const numberValue = parseFloat(data.discountPrice.replace(/,/g, ''));
        const Price = Number(numberValue) * Number(data.cartquantity);
        PriceSubTotal = PriceSubTotal + Number(Price);
        CollectionToSend.push({ total: PriceSubTotal, ...data });
        $("#renderProductCheckColl").append(`
          <tr>
              <td>
                  <div class="d-flex align-items-start justify-content-start mx-1">
                      <div>
                          <img  onclick="clickToOpenProduct('${data.productId}')" src="${data.images[0]}"
                              style="width: 50px; height: 50px; object-fit: cover;" alt="" />
                      </div>
                      <div class="mx-2" style="font-size:12px">
                          <div>${data.name}</div>
                          <div>Quntity : ${data.cartquantity}</div>
                          <div>₹ ${data.discountPrice}.00</div>
                      </div>
                  </div>
              </td>
              <td>
                  <h6 >₹ ${Price}.00</h6>
              </td>
          </tr>
        `);
    });
    document.getElementById('renderSubTotal').innerHTML = '₹ ' + PriceSubTotal + '.00';
    console.log(CollectionToSend)
}



function renderProductCheckOut() {

    PriceSubTotal = 0;

    if (productCollection.length <= 0) {
        console.log("No cart");
        window.location.href = `./index.html?shop_id=${userShopAuthId}`;
    }

    $('#renderProductCheckColl').empty();
    productCollection.forEach((data, index) => {
        Object.keys(data).forEach((key) => {
            console.log(data[key]);

            const numberValue = parseFloat(data[key].discountPrice.replace(/,/g, ''));
            const Price = Number(numberValue) * Number(data[key].cartquantity);
            // const Price = Number(data[key].discountPrice) * Number(data[key].cartquantity);
            PriceSubTotal = PriceSubTotal + Number(Price);
            CollectionToSend.push({ total: PriceSubTotal, ...data[key] });
            $("#renderProductCheckColl").append(`
              <tr>
                  <td>
                      <div class="d-flex align-items-start justify-content-start mx-1">
                          <div>
                              <img  onclick="clickToOpenProduct('${data[key].productId}')" src="${data[key].images[0]}"
                                  style="width: 50px; height: 50px; object-fit: cover;" alt="" />
                          </div>
                          <div class="mx-2" style="font-size:12px">
                              <div>${data[key].name}</div>
                              <div>Quntity : ${data[key].cartquantity}</div>
                              <div>₹ ${data[key].discountPrice}.00</div>
                          </div>
                          <button type="button" id="${key}-removefromcart" onclick="clicktoremoveproductCart('${key}', ${index})"
                                  class="btn text-danger btn-sm mx-1 border-0 shadow-none rounded-0">
                              <i class="fas fa-trash fa-lg"></i>
                          </button>
                      </div>
                  </td>
                  <td>
                      <h6 >₹ ${Price}.00</h6>
                  </td>
              </tr>
            `);
        })
    });
    document.getElementById('renderSubTotal').innerHTML = '₹ ' + PriceSubTotal + '.00';
    console.log(CollectionToSend)
}

function clicktoremoveproductCart(id, index) {
    productCollection.splice(index, 1);
    localStorage.setItem('productCollection', JSON.stringify(productCollection));
    $('#renderProductCheckColl').empty();
    renderProductCheckOut();
}


function clickToSubmitToLead(btnid) {
    console.log(btnid);
    if (productCollection.length > 0 || BuySingleProduct) {
        console.log("Submit");
        console.log(userAuthenticationDocId)
        var leadUserName = document.getElementById('leadUserName');
        var leadUserEmail = document.getElementById('leadUserEmail');
        var leadUsercontactNumber = document.getElementById('leadUsercontactNumber');
        var leadUserAddress = document.getElementById('leadUserAddress');

        if (leadUserName.value !== '' && leadUserEmail.value !== '' && validatePhoneNumber(leadUsercontactNumber.value) === true && leadUserAddress.value !== '') {
            document.getElementById('error-address').classList.remove('is-invalid');
            document.getElementById('error-name').classList.remove('is-invalid');
            document.getElementById('error-email').classList.remove('is-invalid');
            document.getElementById('error-number').classList.remove('is-invalid');
            leadUserAddress.classList.remove('is-invalid');
            leadUserName.classList.remove('is-invalid');
            leadUserEmail.classList.remove('is-invalid');
            leadUsercontactNumber.classList.remove('is-invalid');

            const leadUsers = {
                name: leadUserName.value,
                email: leadUserEmail.value,
                address: leadUserAddress.value,
                contact: leadUsercontactNumber.value
            }
            console.log(leadUsers);
            console.log(CollectionToSend)

            firebase.firestore().collection('EndUsersInfo').doc(endUserDocumentId).update({
                username: leadUserName.value,
                email: leadUserEmail.value,
                contact: leadUsercontactNumber.value
            }).then(() => {
                console.log("Your leadusers added successfully...");
                CollectionToSend.forEach((data) => {
                    firebase.firestore().collection('LeadUsers').doc().set({
                        date: firebase.firestore.Timestamp.fromDate(new Date()),
                        ownerId: userAuthenticationDocId,
                        productDocId: data.productId,
                        productImage: data.images[0],
                        productName: data.name,
                        shopId: data.shopId,
                        userId: endUserDocumentId,
                        userAddress: leadUserAddress.value,
                        userContact: leadUsercontactNumber.value,
                        userName: leadUserName.value,
                    }).then(() => {
                        const productURL = `https://website-texted.web.app/product-info.html?shop_id=${userShopAuthId}/product_id=${data.productId}`;
                        const MESSAGE = `Hello, I am interested in your product: ${data.name}, \n\n${data.description}\n\n${productURL} \n---------------------\nMy Details: ,\nName : ${leadUserName.value},\nContact : ${leadUsercontactNumber.value},\nAddress : ${leadUserAddress.value}.\n`;
                        const encodedMessage = encodeURIComponent(MESSAGE);
                        if (!isMobile) {
                            const url = `https://web.whatsapp.com/send?phone=${SHOPOWNERWHATSAPPNUMBER}&text=${encodedMessage}`;
                            window.open(url);

                        } else {
                            const url = `whatsapp://send?phone=${SHOPOWNERWHATSAPPNUMBER}&text=${encodedMessage}`;
                            window.open(url);
                        }

                    })
                })
            }).then(() => {
                Swal.fire({
                    title: "Successfully..!",
                    text: "Successfully..! Your order completed",
                    icon: "success"
                }).then(() => {
                    if (BuySingleProduct) {
                        window.location.href = `./product-info.html?shop_id=${userShopAuthId}/product_id=${BuySingleProduct[0].productId}`;
                        localStorage.removeItem('BuySingleProduct');
                    } else {
                        window.location.href = `./index.html?shop_id=${userShopAuthId}`;
                        localStorage.removeItem(`productCollection${userShopAuthId}`);
                    }

                })
            })

        } else {
            if (leadUserAddress.value === '') {
                leadUserAddress.classList.add('is-invalid');
                document.getElementById('error-address').classList.add('is-invalid');
            } else {
                document.getElementById('error-address').classList.remove('is-invalid');
                leadUserAddress.classList.remove('is-invalid');
            }
            if (leadUserName.value === '') {
                leadUserName.classList.add('is-invalid');
                document.getElementById('error-name').classList.add('is-invalid');
            } else {
                document.getElementById('error-name').classList.remove('is-invalid');
                leadUserName.classList.remove('is-invalid');
            }
            if (leadUserEmail.value === '') {
                leadUserEmail.classList.add('is-invalid');
                document.getElementById('error-email').classList.add('is-invalid');
            } else {
                document.getElementById('error-email').classList.remove('is-invalid');
                leadUserEmail.classList.remove('is-invalid');
            }
            if (validatePhoneNumber(leadUsercontactNumber.value) === false) {
                leadUsercontactNumber.classList.add('is-invalid');
                document.getElementById('error-number').classList.add('is-invalid');
                // document.getElementById('error-number').innerHTML = 'Please make ';
            } else {
                document.getElementById('error-number').classList.remove('is-invalid');
                leadUsercontactNumber.classList.remove('is-invalid');
            }
        }


    } else {
        console.log("Please add some products in cart")
    }
}


function clickToOpenProduct(docid) {
    console.log(docid);
    window.location.href = `./product-info.html?shop_id=${userShopAuthId}/product_id=${docid}`;
}