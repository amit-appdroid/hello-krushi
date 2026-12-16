
const firebaseConfig = {
  apiKey: "AIzaSyBbyCEOB4c2Fx-kkZNxxBNAOT_YiDTAnqA",
  authDomain: "hello-krushi.firebaseapp.com",
  databaseURL: "https://hello-krushi-default-rtdb.asia-southeast1.firebasedatabase.app",
  projectId: "hello-krushi",
  storageBucket: "hello-krushi.appspot.com",
  messagingSenderId: "460299604264",
  appId: "1:460299604264:web:29a0d4cfe636c3570dc01d",
  measurementId: "G-G0R3DZ93P3"
};
firebase.initializeApp(firebaseConfig);

var userAuthenticationDocId = '';



const body = document.querySelector("body"), nav = document.querySelector("nav"), sidebarOpen = document.querySelector(".sidebarOpen"), siderbarClose = document.querySelector(".siderbarClose");

sidebarOpen.addEventListener("click", () => {
  nav.classList.toggle("active");
  sidebarOpen.classList.toggle('bx-menu');
  sidebarOpen.classList.toggle('bx-x');
});


function clickToOpenCreateUser(param) {
  if (param === 'create') {
    document.getElementById('SIGNIN-USER').classList.add('d-none');
    document.getElementById('SIGNUP-USER').classList.remove('d-none');
  } else {
    document.getElementById('SIGNIN-USER').classList.remove('d-none');
    document.getElementById('SIGNUP-USER').classList.add('d-none');
  }
}

const queryString = window.location.search;
const queryParamsArray = queryString.substring(1).split("/" || "%2F");
const queryParams = {};
queryParamsArray.forEach(param => {
  const [key, value] = param.split("=" || "%3D");
  queryParams[key] = value;
});

const userShopAuthId = queryParams['shop_id'];

jQuery(window).on("load", function () {
  setTimeout(() => {
    console.log(userShopAuthId);
    if (!userShopAuthId) {
      // Swal.fire("Oops!", "Please check your URL, you missed out the shop ID.", "warning");

      // Show Bootstrap modal
      const errorModal = new bootstrap.Modal(document.getElementById("errorModal"));
      // const errorModal = new bootstrap.Modal(document.getElementById("GOOGLE"));
      errorModal.show();
      document.querySelector('.hk-content').classList.add('d-none');
      document.querySelector('.spinner').classList.remove('d-none');
      return;
    } else {
      document.querySelector('.spinner').classList.add('d-none');
      document.querySelector('.hk-content').classList.remove('d-none');
    }
  }, 1000)
});


function clickToOpenMenuItems(params) {
  window.location.href = `./${params}?shop_id=${userShopAuthId}`;
}

var productCollection = JSON.parse(localStorage.getItem(`productCollection${userShopAuthId}`)) || [];


console.log(productCollection);


var itemsAddIntoColl = {};

const ActualData = {};

function clickToAddCartFromEnd(docId) {

  itemsAddIntoColl = {};

  document.getElementById(`addtocart-${docId}`).innerHTML = '<i class="fas fa-spinner fa-spin"></i>';

  firebase.firestore().collection('ECommerce').doc(docId).get().then((doc) => {

    if (!doc.exists) {
      alert("No data available..");
      document.getElementById(`addtocart-${docId}`).innerHTML = 'ADD TO CART';
    } else {

      itemsAddIntoColl[docId] = {
        isPresent: true,
        productId: docId,
        shopId: userShopDocumentId,
        cartquantity: 1,
        images: doc.data().images ? doc.data().images : [doc.data().image],
        name: doc.data().title,
        discount: doc.data().discount,
        description: doc.data().description,
        price: doc.data().price,
        discountPrice: doc.data().discountPrice,
        shopauthId: userShopAuthId,
        endUserDocId: endUserDocumentId || ''
      }

      console.log(productCollection)

      var existingProductIndex = productCollection.findIndex(item => Object.keys(item)[0] === docId);

      if (existingProductIndex !== -1) {
        // productCollection[existingProductIndex][docId].cartquantity++;
      } else {
        productCollection.push(itemsAddIntoColl);
      }
      console.log(productCollection);
    }
  }).then(() => {

    // ActualData[userShopAuthId] = productCollection;
    // console.log(ActualData);

    localStorage.setItem(`productCollection${userShopAuthId}`, JSON.stringify(productCollection));
    // localStorage.setItem('productCollectionName', JSON.stringify(userShopAuthId));

    renderIsLoggedIn(isLoggedIn);

    document.getElementById(`addtocart-${docId}`).innerHTML = 'ADDED';
    $(`#updateCartOption-${docId}`).html(`
      <button type="button" id="removefromcart-${docId}" onclick="clickToRemoveCartFromEnd('${docId}')" class="btn btn-warning border-0 shadow-sm rounded-0">
          ADDED
      </button>
    `);
  })

}

function clickToRemoveCartFromEnd(docId) {

  if (productCollection.length > 0) {
    document.getElementById(`removefromcart-${docId}`).innerHTML = '<i class="fas fa-spinner fa-spin"></i>';
    const indexOfProduct = productCollection.findIndex(item => Object.keys(item)[0] === docId);
    if (indexOfProduct !== -1) {
      console.log("Index of", docId, ":", indexOfProduct);
      productCollection.splice(indexOfProduct, 1);

      localStorage.setItem(`productCollection${userShopAuthId}`, JSON.stringify(productCollection));
      localStorage.setItem('productCollectionName', JSON.stringify(userShopAuthId));
      renderIsLoggedIn(isLoggedIn);

      document.getElementById(`removefromcart-${docId}`).innerHTML = 'ADD TO CART';
      $(`#updateCartOption-${docId}`).empty();
      $(`#updateCartOption-${docId}`).append(`
        <button type="button" id="addtocart-${docId}" onclick="clickToAddCartFromEnd('${docId}')"  class="btn btn-warning border-0 shadow-sm rounded-0">
            ADD TO CART
        </button>
      `);
    }
  }
}


function clickToRegisterWIthGoogle(btnid) {
  console.log(btnid);
  var provider = new firebase.auth.GoogleAuthProvider();
  firebase.auth()
    .signInWithPopup(provider)
    .then((result) => {
      var credential = result.credential;
      var token = credential.accessToken;
      var user = result.user;
      firebase.firestore().collection("EndUsersInfo").doc(user.uid).get().then((doc) => {
        if (!doc.exists) {
          firebase.firestore().collection("EndUsersInfo").doc(user.uid).set({
            username: user.displayName ? user.displayName : "",
            signInMethod: "google",
            userProfilePic: user.photoURL ? user.photoURL : "",
            email: user.email ? user.email : "",
            userId: user.uid,
            date: firebase.firestore.Timestamp.fromDate(new Date())
          }).then(() => {
            $("#modal-login").modal('hide');
            localStorage.setItem("isLoggedIn", true);
            localStorage.setItem("endUserDocumentId", user.uid);
            window.location.reload();
          })
        } else {
          $("#modal-login").modal('hide');
          localStorage.setItem("isLoggedIn", true);
          localStorage.setItem("endUserDocumentId", user.uid);
          window.location.reload();
        }
      })

    })
    .catch((error) => {
      console.error('Error verifying Google Auth:', error);
    });
}


var PriceSubTotal = 0;

$(document).ready(function () {
  renderIsLoggedIn(isLoggedIn);

  firebase.firestore().collection('Shops').doc(userShopAuthId).get().then((doc) => {
    if (doc.exists) {
      const shopData = doc.data();
      userAuthenticationDocId = shopData.userDocID;
      console.log("User Auth Doc ID:", userAuthenticationDocId);
      document.getElementById('login-logo-update').src = shopData.shopLogo;
      document.querySelector('.footer-logo').innerHTML = `<span style="font-size: 25px; font-weight: bold;" class="text-white text-center pb-3">${shopData.shopName}</span>`
      document.getElementById('copyright-footer').innerHTML = `<a href="https://app.hellokrushi.com/e-dukan/" class="text-white text-center" style="list-style: none; text-decoration: none;" target="_blank"><span>&copy;${shopData.shopName}. Powered & Maintained by <b>Hello Krushi Services Pvt Ltd.</b></span></a>`;
      // Remove existing Open Graph meta tags
      document.querySelectorAll("meta[property^='og:']").forEach(tag => tag.remove());

      // Set new meta tags
      const metaTags = [
        { property: "og:title", content: shopData.shopName || "Untitled Shop" },
        { property: "og:description", content: shopData.description || "No description available." },
        { property: "og:image", content: shopData.shopLogo || shopData.ImageURL || "default-image.jpg" },
        { property: "og:url", content: window.location.href }
      ];

      const link = document.createElement("link");
      link.rel = "icon";
      link.href = shopData.shopLogo;
      document.head.appendChild(link);

      // Append meta tags dynamically
      metaTags.forEach(tag => {
        const meta = document.createElement("meta");
        meta.setAttribute("property", tag.property);
        meta.setAttribute("content", tag.content);
        document.head.appendChild(meta);
      });

      console.log("Meta tags updated successfully!");
    }
  })

  // document.getElementById('renderLoginUser').innerHTML = '<img src="./img/person.svg" style="width: 30px; height: 30px; border-radius: 50%;" alt="">';
  firebase.firestore().collection('CompanyPoliciesLinks').doc('PolicyLinks').get().then((doc) => {
    $("#policies-nav-items").html(`
        <li><a target="_blank" href="${doc.data().aboutus}">About Us</a></li>
        <li><a target="_blank" href="${doc.data().returnpolicy}">Refund Policy</a></li>
        <li><a target="_blank" href="${doc.data().privacypolicy}">Privacy & Policy</a></li>
        <li><a target="_blank" href="${doc.data().termcondition}">Terms & Conditions</a></li>
      `);
  })


})

var CartProdcutTrue = '';



function renderIsLoggedIn(login) {
  if (login) {

    if (productCollection.length > 0) {
      PriceSubTotal = 0;
      $("#renderCartCollection").html('');
      document.getElementById('renderCartSubTotalPrice').classList.remove('d-none');
      document.getElementById('renderCartCount').classList.remove('d-none');
      document.getElementById('noCartAvailable').classList.add('d-none');
      document.getElementById('CartAvailabe').classList.remove('d-none');
      document.getElementById('renderCartCount').innerHTML = productCollection.length;
      productCollection.forEach((data, index) => {
        Object.keys(data).forEach((key) => {
          if (data[key].endUserDocId === endUserDocumentId) {
            console.log(data[key])
            const numberValue = parseFloat(data[key].discountPrice.replace(/,/g, ''));
            const Price = Number(numberValue) * Number(data[key].cartquantity);
            PriceSubTotal = PriceSubTotal + Number(Price);
            $("#renderCartCollection").append(`
                <tr>
                    <td>
                        <div class="d-flex align-items-start justify-content-start mx-1">
                            <div>
                                <img src="${data[key].images ? data[key].images[0] : data[key].image[0]}"
                                    style="width: 50px; height: 50px; object-fit: cover;" alt="" />
                            </div>
                            <div class="mx-2" style="font-size : 10px; font-weight: 500;">
                                <div class="mb-1">${data[key].name}</div>
                                <div>Quntity : ${data[key].cartquantity}</div>
                                <div class="mb-1">₹ ${data[key].discountPrice}.00</div>
                            </div>
                            <button type="button" id="${key}-removefromcart" onclick="clicktoremoveproductCart('${key}', ${index})"
                                    class="btn text-danger btn-sm mx-1 border-0 shadow-none rounded-0">
                                <i class="fas fa-trash fa-lg"></i>
                            </button>
                        </div>
                    </td>
                    <td class="text-end" >
                        <div style="font-size : 9px; font-weight: 500;" > ${data[key].cartquantity} x ₹ ${data[key].discountPrice}.00 = ₹ ${Price}.00</div>
                        <div class="mt-2 mb-2" style="width: 100%; height: 1px; border: 1px dashed black" ></div>
                        <h6>₹ ${Price}.00</h6>
                    </td>
                </tr>
              `);
          }

        });
      })
      $("#renderCartSubTotalPrice").html(`
        <div class="d-flex align-items-center justify-content-around">
            <div style="font-size: 20px;">Sub Total</div>
            <div style="font-size: 18px; font-weight: bold;" >₹ ${PriceSubTotal}.00</div>
        </div>
        <hr>
        <div class="text-center">
            <button type="button" id="clickToSubmitCartCollection" onclick="clickToSubmitCartCollection(this.id)" class="btn btn-success border-0 shadow-none rounded-0 mb-2">
                CHECK OUT
            </button>
        </div>
      `);
    } else {
      document.getElementById('renderCartSubTotalPrice').classList.add('d-none');
      document.getElementById('renderCartCount').classList.add('d-none');
      document.getElementById('noCartAvailable').classList.remove('d-none');
      document.getElementById('CartAvailabe').classList.add('d-none');
    }
  } else {

    if (productCollection.length > 0) {
      PriceSubTotal = 0;
      console.log("continue shopping..");
      $("#renderCartCollection").html('');

      document.getElementById('renderCartSubTotalPrice').classList.remove('d-none');
      document.getElementById('renderCartCount').classList.remove('d-none');
      document.getElementById('noCartAvailable').classList.add('d-none');
      document.getElementById('CartAvailabe').classList.remove('d-none');
      document.getElementById('renderCartCount').innerHTML = productCollection.length;

      productCollection.forEach((data, index) => {
        Object.keys(data).forEach((key) => {
          console.log(data[key]);
          const numberValue = parseFloat(data[key].discountPrice.replace(/,/g, ''));

          console.log(numberValue);
          const Price = Number(numberValue) * Number(data[key].cartquantity);
          PriceSubTotal = PriceSubTotal + Number(Price);
          $("#renderCartCollection").append(`
            <tr>
                <td>
                    <div class="d-flex align-items-start justify-content-start mx-1">
                        <div>
                            <img src="${data[key].images[0]}"
                                style="width: 50px; height: 50px; object-fit: cover;" alt="" />
                        </div>
                        <div class="mx-2" style="font-size : 10px; font-weight: 500;">
                            <div class="mb-1 product-name-trucut">${data[key].name}</div>
                            <div>Quntity : ${data[key].cartquantity}</div>
                            <div class="mb-1">₹ ${data[key].discountPrice}.00</div>
                        </div>
                        <button type="button" id="${key}-removefromcart" onclick="clicktoremoveproductCart('${key}', ${index})"
                                class="btn text-danger btn-sm mx-1 border-0 shadow-none rounded-0">
                            <i class="fas fa-trash fa-lg"></i>
                        </button>
                    </div>
                </td>
                <td class="text-end" style="line-height: 15px;" > 
                    <div style="font-size : 9px; font-weight: 500;" > ${data[key].cartquantity} x ₹ ${data[key].discountPrice}.00 = ₹ ${Price}.00</div>
                    <div class="mt-2 mb-2" style="width: 100%; height: 1px; border: 1px dashed black" ></div>
                    <h6>₹ ${Price}.00</h6>
                </td>
            </tr>
          `);
        })
      })
      $("#renderCartSubTotalPrice").html(`
        <div class="d-flex align-items-center justify-content-around">
            <div style="font-size: 20px;">Sub Total</div>
            <div style="font-size: 18px; font-weight: bold;" >₹ ${PriceSubTotal}.00</div>
        </div>
        <hr>
        <div class="text-center">
            <button type="button" id="clickToSubmitCartCollection" onclick="clickToSubmitCartCollection(this.id)" class="btn btn-success border-0 shadow-none rounded-0 mb-2">
                CHECK OUT
            </button>
        </div>
      `);
    } else {
      document.getElementById('renderCartSubTotalPrice').classList.add('d-none');
      document.getElementById('renderCartCount').classList.add('d-none');
      document.getElementById('noCartAvailable').classList.remove('d-none');
      document.getElementById('CartAvailabe').classList.add('d-none');
      console.log("continue shopping..");
    }
  }
}


function clicktoremoveproductCart(id, index) {

  productCollection.splice(index, 1);

  localStorage.setItem(`productCollection${userShopAuthId}`, JSON.stringify(productCollection));
  localStorage.setItem('productCollectionName', JSON.stringify(userShopAuthId));
  renderIsLoggedIn(isLoggedIn);
  console.log(productCollection);
}

function increaseCount(action, id) {

  var value = parseInt(document.getElementById(`addToCartCount-${id}`).value);
  var newValue;

  if (action === 'plus') {
    newValue = value + 1;
  } else if (action === 'minus' && value > 1) {
    newValue = value - 1;
  } else {
    return;
  }

  document.getElementById(`addToCartCount-${id}`).value = newValue;
}


$("#inputsearchvalue").on('keydown', function (event) {
  if (event.keyCode === 13) {
    event.preventDefault();
    clickToSearchProductValue();
  }
});


function clickToOpenSearch() {
  $("#inputsearchvalue").focus();
}

function clickToSearchProductValue() {

  var inputsearchvalue = document.getElementById('inputsearchvalue').value;

  var inputVal = inputsearchvalue.toLowerCase();
  document.getElementById('inputsearchvalue').value = '';

  const productName = inputVal.replace(/ /g, '+');
  console.log(productName);

  window.location.href = `./products.html?shop_id=${userShopAuthId}/productname=${productName}`;

}


function clickToLoginPage() {

  if (isLoggedIn) {
    $("#modal-login").modal('hide');
  } else {
    $("#modal-login").modal('show');
  }

}

// var isLoggedIn = localStorage.getItem("isLoggedIn");
// var endUserDocumentId = localStorage.getItem("endUserDocumentId");

var isLoggedIn = localStorage.getItem("isLoggedIn");
var endUserDocumentId = localStorage.getItem("endUserDocumentId") || 'z3r9tJTp1cMspKvo3zdRQqrhkF23';
var productCollectionName = localStorage.getItem('productCollectionName');

console.log(productCollectionName)

if (isLoggedIn) {
  document.getElementById('renderLoginUser').classList.add('d-none');
  document.getElementById('renderLogOutUser').classList.remove('d-none');
  document.querySelector(".orders-link").classList.remove("d-none");
  if (productCollection.length > 0) {
    productCollection.forEach((data, index) => {
      Object.keys(data).forEach((key) => {
        data[key].endUserDocId = endUserDocumentId;
      })
    })


    localStorage.setItem(`productCollection${userShopAuthId}`, JSON.stringify(productCollection));
    localStorage.setItem('productCollectionName', JSON.stringify(userShopAuthId));
  } else {
    console.log("Cart collection empty..")
  }

  firebase.firestore().collection('EndUsersInfo').doc(endUserDocumentId).get().then((doc) => {
    if (doc.exists) {
      NO_Profile(doc.data().userProfilePic, doc.data().username, 'enduserPhotoURL');
      // document.getElementById('enduserPhotoURL').src = doc.data().userProfilePic || './img/a.svg';
    } else {
      console.log("No document data available...")
    }
  })

} else {
  document.getElementById('renderLoginUser').classList.remove('d-none');
  document.getElementById('renderLogOutUser').classList.add('d-none');
  document.querySelector(".orders-link").classList.add("d-none");
}


// $("#renderLogOutUser").on('click', function () {
//   SignOut();
// })


function clickToSubmitCartCollection(id) {
  document.getElementById(id).innerHTML = '<i class="fas fa-spinner fa-spin"></i>';
  if (isLoggedIn) {
    console.log('go to checkout page...');
    document.getElementById(id).innerHTML = 'CHECK OUT';
    localStorage.removeItem('BuySingleProduct');
    window.location.href = `./checkout.html?shop_id=${userShopAuthId}`;
  } else {
    document.getElementById(id).innerHTML = 'CHECK OUT';
    $("#offcanvasCartData").offcanvas('hide');
    $("#modal-login").modal('show');
  }
}


function renderFunctionUrl(facebook, instagram, youtube) {

  document.getElementById('renderfacebookurl').href = facebook;
  document.getElementById('renderinstagramurl').href = instagram;
  document.getElementById('renderyoutubeurl').href = youtube;
  document.getElementById('facebookUrl').href = facebook;
  document.getElementById('instagramUrl').href = instagram;
  document.getElementById('youtubeUrl').href = youtube;
}


function NO_Profile(params, params1, params2) {
  // console.log(params, params1, params2)
  if (params !== "") {
    document.getElementById(params2).src = params;
  }
  else {
    var PriflePic;

    var english = /^[A-Za-z0-9]*$/;
    var check = params1

    if (english.test(check.charAt(0)) == true) {
      var UserName_Copy = (params1.match(/[a-zA-Z]/) || []).pop().toLowerCase();
      switch (UserName_Copy.charAt(0).toLowerCase()) {

        case 'a':
          PriflePic = "./img/a.svg";
          break;

        case 'b':
          PriflePic = "./img/b.svg";
          break;

        case 'c':
          PriflePic = "./img/c.svg";
          break;

        case 'd':
          PriflePic = "./img/d.svg";
          break;

        case 'e':
          PriflePic = "./img/e.svg";
          break;

        case 'f':
          PriflePic = "./img/f.svg";
          break;

        case 'g':
          PriflePic = "./img/g.svg";
          break;

        case 'h':
          PriflePic = "./img/h.svg";
          break;

        case 'i':
          PriflePic = "./img/i.svg";
          break;

        case 'j':
          PriflePic = "./img/j.svg";
          break;

        case 'k':
          PriflePic = "./img/k.svg";
          break;

        case 'l':
          PriflePic = "./img/l.svg";
          break;

        case 'm':
          PriflePic = "./img/m.svg";
          break;

        case 'n':
          PriflePic = "./img/n.svg";
          break;

        case 'o':
          PriflePic = "./img/o.svg";
          break;

        case 'p':
          PriflePic = "./img/p.svg";
          break;

        case 'q':
          PriflePic = "./img/q.svg";
          break;

        case 'r':
          PriflePic = "./img/r.svg";
          break;

        case 's':
          PriflePic = "./img/s.svg";
          break;

        case 't':
          PriflePic = "./img/t.svg";
          break;

        case 'u':
          PriflePic = "./img/u.svg";
          break;

        case 'v':
          PriflePic = "./img/v.svg";
          break;

        case 'w':
          PriflePic = "./img/w.svg";
          break;

        case 'x':
          PriflePic = "./img/x.svg";
          break;

        case 'y':
          PriflePic = "./img/y.svg";
          break;

        case 'z':
          PriflePic = "./img/z.svg";
          break;

      }
    }
    else {
      PriflePic = "./img/person.svg";
    }
    document.getElementById(params2).src = PriflePic;

  }
}

