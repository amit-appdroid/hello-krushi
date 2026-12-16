
var firestore = firebase.firestore();

var userdoc = localStorage.getItem('userDocId') ? localStorage.getItem("userDocId") : "rYhi9GJzbdnoVtzlvkSn";
var userId = localStorage.getItem('UserId');

var lastVisibleProduct;

document.getElementById("LoadMoreButton").style.display = "none";



var docRef = firestore.collection("Userinfo").doc(userdoc);
docRef.get().then((doc) => {
    if (doc.exists) {
        //    document.getElementById("profile_pic")

        NO_Profile(doc.data().userProfilePic, doc.data().userName)
        document.getElementById("User_Name").innerText = doc.data().userName

    }
}).catch((error) => {
    console.log("Error getting document:", error);
});

function NO_Profile(params, params1) {
    if (params !== "") {

        document.getElementById("profile_pic").src = params;

    }
    else {
        var PriflePic;

        var english = /^[A-Za-z0-9]*$/;
        var check = params1

        if (english.test(check.charAt(0)) == true) {
            var UserName_Copy = (params1.match(/[a-zA-Z]/) || []).pop().toLowerCase();
            switch (UserName_Copy.charAt(0).toLowerCase()) {

                case 'a':
                    PriflePic = "/img/a.svg";
                    break;

                case 'b':
                    PriflePic = "/img/b.svg";
                    break;

                case 'c':
                    PriflePic = "/img/c.svg";
                    break;

                case 'd':
                    PriflePic = "/img/d.svg";
                    break;

                case 'e':
                    PriflePic = "/img/e.svg";
                    break;

                case 'f':
                    PriflePic = "/img/f.svg";
                    break;

                case 'g':
                    PriflePic = "/img/g.svg";
                    break;

                case 'h':
                    PriflePic = "/img/h.svg";
                    break;

                case 'i':
                    PriflePic = "/img/i.svg";
                    break;

                case 'j':
                    PriflePic = "/img/j.svg";
                    break;

                case 'k':
                    PriflePic = "/img/k.svg";
                    break;

                case 'l':
                    PriflePic = "/img/l.svg";
                    break;

                case 'm':
                    PriflePic = "/img/m.svg";
                    break;

                case 'n':
                    PriflePic = "/img/n.svg";
                    break;

                case 'o':
                    PriflePic = "/img/o.svg";
                    break;

                case 'p':
                    PriflePic = "/img/p.svg";
                    break;

                case 'q':
                    PriflePic = "/img/q.svg";
                    break;

                case 'r':
                    PriflePic = "/img/r.svg";
                    break;

                case 's':
                    PriflePic = "/img/s.svg";
                    break;

                case 't':
                    PriflePic = "/img/t.svg";
                    break;

                case 'u':
                    PriflePic = "/img/u.svg";
                    break;

                case 'v':
                    PriflePic = "/img/v.svg";
                    break;

                case 'w':
                    PriflePic = "/img/w.svg";
                    break;

                case 'x':
                    PriflePic = "/img/x.svg";
                    break;

                case 'y':
                    PriflePic = "/img/y.svg";
                    break;

                case 'z':
                    PriflePic = "/img/z.svg";
                    break;

            }
        }
        else {
            PriflePic = "/img/person.svg";
        }
        document.getElementById("profile_pic").src = PriflePic;

    }
}
function product(params) {
    firestore.collection("ECommerce").where("ownerId", "==", userId).limit(6)
        .get()
        .then((querySnapshot) => {

            if (querySnapshot.size == 0) {
                document.getElementById("LoadMoreButton").style.display = "none"
            } else {
                document.getElementById("LoadMoreButton").style.display = "flex"
            }


            lastVisibleProduct = querySnapshot.docs[querySnapshot.docs.length - 1];
            querySnapshot.forEach((doc) => {
                // doc.data() is never undefined for query doc snapshots



                $("#userProductsList").append(`<div id="${doc.id}" class="col-xl-3 col-md-6 mb-4" style="display: flex;margin-bottom: 1rem">
            <div class="card shadow-sm h-20" style="width: 20rem;margin-right: 1rem;">
                <div class="card-body">
               
                <div id="Product_title" style="display: flex;justify-content: space-between;">
        
                <h5 class="d-flex align-items-center mb-3" style="color:black; font-weight: bold;" >${doc.data().title}</h>
                </div>
                <span>${moment(doc.data().date.toDate()).format('LL')}</span>
                <img src="${doc.data().image}" class="rounded " alt="Responsive image" style="width: 288px;height=288px">
            </div>
            <div id="utilities" style="
            display: flex;
            justify-content: space-around;
            margin-bottom: 1rem;
        
          
        ">
                <a  class="btn btn-info btn-icon-split" id="${doc.id}" onclick= "openProductInfo(this.id)" >
                    <span  class="icon text-white-50" >
                        <i class="fas fa-info-circle"></i>
                    </span>
                    <span class="text" style="color: white">View</span>
                </a>
                <a  class="btn btn-danger btn-icon-split" id="${doc.id}" onclick = "deleteproduct(this.id)">
                    <span class="icon text-white-50">
                        <i class="fas fa-trash"></i>
                    </span>
                    <span class="text" style="color: white">Remove</span>
                </a>
            </div>
            </div>
            
        </div>`)
            });
        }).then(() => {

            document.getElementById("NoProduct").style.display = "none";
            document.getElementById("UserProductList").style.display = "";

            if (document.getElementById("userProductsList").childElementCount == 0) {

                $("#userProductsList").append(`<div id="NoProduct" style="width: 200rem;display: flex;justify-content: center;"> <lottie-player src="https://assets10.lottiefiles.com/packages/lf20_y6ilh1zw.json"  background="transparent"  speed="1.5"  style="width: 400px; height: 400px;"  loop autoplay></lottie-player> </div>
            `)

            }
            else {

            }
        })
        .catch((error) => {
            console.log("Error getting documents: ", error);
        });


}
product();

function GetMoreproduct() {
    firestore.collection("ECommerce").where("ownerId", "==", userId).startAfter(lastVisibleProduct).limit(6)
        .get()
        .then((querySnapshot) => {
            lastVisibleProduct = querySnapshot.docs[querySnapshot.docs.length - 1];
            console.log("In Load More Stop", querySnapshot.docs.length);
            if (querySnapshot.docs.length == 0) {
                document.getElementById("LoadMoreButton").style.display = "none"
            }
            else {
                document.getElementById("LoadMoreButton").style.display = "flex"
            }
            querySnapshot.forEach((doc) => {
                // doc.data() is never undefined for query doc snapshots


                console.log("Data", doc.data());

                $("#userProductsList").append(`<div id="${doc.id}" class="col-xl-3 col-md-6 mb-4" style="display: flex;margin-bottom: 1rem">
            <div class="card shadow-sm h-20" style="width: 20rem;margin-right: 1rem;">
                <div class="card-body">
               
                <div id="Product_title" style="display: flex;justify-content: space-between;">
        
                <h5 class="d-flex align-items-center mb-3" style="color:black; font-weight: bold;" >${doc.data().title}</h>
                </div>
                <span>${moment(doc.data().date.toDate()).format('LL')}</span>
                <img src="${doc.data().image}" class="rounded " alt="Responsive image" style="width: 288px;height=288px">
            </div>
            <div id="utilities" style="
            display: flex;
            justify-content: space-around;
            margin-bottom: 1rem;
        
          
        ">
                <a  class="btn btn-info btn-icon-split" id="${doc.id}" onclick= "openProductInfo(this.id)" >
                    <span  class="icon text-white-50" >
                        <i class="fas fa-info-circle"></i>
                    </span>
                    <span class="text" style="color: white">View</span>
                </a>
                <a  class="btn btn-danger btn-icon-split" id="${doc.id}" onclick = "deleteproduct(this.id)">
                    <span class="icon text-white-50">
                        <i class="fas fa-trash"></i>
                    </span>
                    <span class="text" style="color: white">Remove</span>
                </a>
            </div>
            </div>
            
        </div>`)
            });
        })
        .catch((error) => {
            console.log("Error getting documents: ", error);
        });
}

function openProductInfo(params) {
    console.log("this is modal fucntiom")
    var ECommerceDocRef = firestore.collection("ECommerce").doc(params);
    ECommerceDocRef.get().then((doc) => {
        if (doc.exists) {
            //    document.getElementById("profile_pic")
            var PriflePic;

            var english = /^[A-Za-z0-9]*$/;
            var check = doc.data().userName


            if (doc.data().userProfilePic == "") {

                if (english.test(check.charAt(0)) == true) {
                    var UserName_Copy = (doc.data().userName.match(/[a-zA-Z]/) || []).pop().toLowerCase();
                    switch (UserName_Copy.charAt(0).toLowerCase()) {

                        case 'a':
                            PriflePic = "/imges/a.svg";
                            break;

                        case 'b':
                            PriflePic = "/imges/b.svg";
                            break;

                        case 'c':
                            PriflePic = "/imges/c.svg";
                            break;

                        case 'd':
                            PriflePic = "/imges/d.svg";
                            break;

                        case 'e':
                            PriflePic = "/imges/e.svg";
                            break;

                        case 'f':
                            PriflePic = "/imges/f.svg";
                            break;

                        case 'g':
                            PriflePic = "/imges/g.svg";
                            break;

                        case 'h':
                            PriflePic = "/imges/h.svg";
                            break;

                        case 'i':
                            PriflePic = "/imges/i.svg";
                            break;

                        case 'j':
                            PriflePic = "/imges/j.svg";
                            break;

                        case 'k':
                            PriflePic = "/imges/k.svg";
                            break;

                        case 'l':
                            PriflePic = "/imges/l.svg";
                            break;

                        case 'm':
                            PriflePic = "/imges/m.svg";
                            break;

                        case 'n':
                            PriflePic = "/imges/n.svg";
                            break;

                        case 'o':
                            PriflePic = "/imges/o.svg";
                            break;

                        case 'p':
                            PriflePic = "/imges/p.svg";
                            break;

                        case 'q':
                            PriflePic = "/imges/q.svg";
                            break;

                        case 'r':
                            PriflePic = "/imges/r.svg";
                            break;

                        case 's':
                            PriflePic = "/imges/s.svg";
                            break;

                        case 't':
                            PriflePic = "/imges/t.svg";
                            break;

                        case 'u':
                            PriflePic = "/imges/u.svg";
                            break;

                        case 'v':
                            PriflePic = "/imges/v.svg";
                            break;

                        case 'w':
                            PriflePic = "/imges/w.svg";
                            break;

                        case 'x':
                            PriflePic = "/imges/x.svg";
                            break;

                        case 'y':
                            PriflePic = "/imges/y.svg";
                            break;

                        case 'z':
                            PriflePic = "/imges/z.svg";
                            break;

                    }
                }
                else {
                    PriflePic = "/imges/person.svg";
                }
            }
            else {
                PriflePic = doc.data().userProfilePic

            }
            document.getElementById("product_tile").innerText = doc.data().title
            document.getElementById("product-post-img").src = doc.data().image
            document.getElementById("product-discription").innerHTML = doc.data().description
            document.getElementById("product-price").innerText = doc.data().price
            document.getElementById("discount-price").innerHTML = doc.data().discountPrice
            document.getElementById("discount-in-percent").innerText = doc.data().discount
            document.getElementById("quantity").innerText = doc.data().quantity

        }
    }).catch((error) => {
        console.log("Error getting document:", error);
    });


    $('#viewProductModelPost').modal();


}

deleteproduct = (id) => {

    swal({
        title: "Are you sure?",
        text: "Do you want to Delete this Product",
        icon: "warning",
        buttons: !0,
        dangerMode: !0
    }).then(n => {
        n && firestore.collection("postFeedData").doc(`${id}`).delete()


            .then(function () {
                let subsWrapper = document.getElementById(`${id}`)
                subsWrapper.remove();
                swal("Successfull", "Product Deleted ", "success")
            }).catch(function (e) {
                console.error("Error removing document: ", e)
            })
    })
}

var UNITS = ["", "युनिट", "नग", "पिशवी", "ट्रे"];

var CATEGORIES = ["शेतमाल", "खत दुकान / कृषी सेवा केंद्र", "भाडेतत्वावर सेवा", "रोपवाटीका", "खते", "अवजारे व वाहने", "जमीन खरेदी विक्री", "पशू खरेदी विक्री", "बी-बियाणे खरेदी विक्री", "शेतीपूरक व्यवसाय", "कृषी पर्यटन केंद्र", "मजूर/कामगार/चिटबाॅय", "मजूर/कामगार/चिटबाॅय", "प्लंबर/वायरमन", "पशू चिकित्सक", "पोल्ट्री फार्म", "शेळी/मेंढीपालन", "दुग्धव्यवसाय", "शेतीविषयक सेवा", "कृषी प्रक्रीया उद्योग", "इतर व्यवसाय"];

var LAT_LNG = {};

var serialNumber = 0;
var tempData = [];
var tempIndex = 0;
var OrginalData = [];

function renderProductShops() {
    $("#renderProductShops").html('');
    serialNumber = 0;
    tempData = [];
    tempIndex = 0;
    OrginalData = [];

    firebase.firestore().collection('ShopProducts').where('ownerId', '==', userdoc).get().then((querySnapshot) => {
        querySnapshot.forEach((doc) => {
            console.log(doc.data())
            tempData.push({
                ...doc.data(),
                srNo: ++serialNumber,
                documentID: doc.id
            });
            const id = doc.id;
            $("#renderProductShops").append(`
                <div class="col-sm-6 col-md-3 col-lg-3 mb-4" id="${id}-parent">
                    <div class="card" style="width: 100%; height: 100%;">
                        <div id="data_${id}" class="carousel slide" data-ride="carousel">
                            <ol class="carousel-indicators">
                                ${doc.data().images.map((img, index) => `
                                    <li data-target="#data_${id}" data-slide-to="${index}" class="${index === 0 ? 'active' : ''}"></li>
                                `).join('')}
                            </ol>
                            <div class="carousel-inner">
                                ${doc.data().images.map((img, index) => `
                                    <div class="carousel-item ${index === 0 ? 'active' : ''}" data-interval="${index === 0 ? '3000' : '1000'}">
                                        <img src="${img}" class="d-block w-100" width="100" height="200" alt="${index}">
                                    </div>
                                `).join('')}
                            </div>
                        </div>
                        <div class="card-body" style="font-size: 12px">
                            <p class="blogShow card-title" id="${id}"><strong>Title:</strong><span>${doc.data().title}</span></p>
                            <p class="blogShow card-text" id="${id}" align="justify"><strong>Category:</strong> <span>${doc.data().category}</span></p>
                            <p class="blogShow card-text" id="${id}" align="justify" "><strong>Price:</strong> <span style="text-decoration:line-through;"> RS.${doc.data().price}</span></p>
                            <p class="blogShow card-text" id="${id}" align="justify"><strong>Discount Off:</strong> <span>${doc.data().discount}%</span></p>
                            <p class="blogShow card-text" id="${id}" align="justify"><strong>Discount Price:</strong><span> RS.${doc.data().discountPrice}</span></p>
                        </div>
                        <div class="card-footer bg-transparent border-0 d-flex align-item-center justify-content-end">
                            <div>
                                <button type="button" class="btn btn-sm btn-info float-right mr-2" data-toggle="modal" data-target=".bd-product-modal-lg" id="${id}" onclick="EditProductInfo('${id}')" data-toggle='modal' data-target='#exampleModal'>
                                    <i class="fas fa-pencil-alt"></i>
                                </button>
                                <button type="button" class="btn btn-sm btn-danger float-right mr-2" id="${id}" onclick="DeleteProduct('${id}')">
                                    <i class="fas fa-trash-alt"></i>
                                </button>
                            </div>
                        </div>
                    </div>
                </div>
            `);
        })
    })

}
renderProductShops();
var DistrictsARRAY = [];
var selectedDist = '';
var selectedDist = '';

(function () {
    $("#ProductCategory").html('<option value="" selected disabled>Choose Category</option>');
    CATEGORIES.forEach((cat) => {
        $("#ProductCategory").append(`
            <option value="${cat}">${cat}</option>
        `);
    })

    $("#Units").empty('');
    UNITS.forEach((unit) => {
        $("#Units").append(`
            <option value="${unit}">${unit}</option>
        `);
    })

    fetch(`https://us-central1-network-drive-831b7.cloudfunctions.net/app/get/allDistricts`).then((res) => {
        return res.json();
    }).then((data) => {
        DistrictsARRAY = data;

        selectedDist = '';
        SelectedTah = '';
        $("#Districts").html(`<option value="" selected disabled>Choose District</option>`);
        data.forEach((dist) => {
            $("#Districts").append(`
                <option value="${dist.district}">${dist.district}</option>
            `);
        })
        $("#Districts").change(function () {
            selectedDist = $(this).val();
            $("#Tahasils").html(`<option value="" selected disabled>Choose Taluka</option>`);
            data.filter((dist) => {
                if (dist.district == selectedDist) {
                    dist.subDistricts.forEach((subDis) => {
                        $("#Tahasils").append(`<option value="${subDis.subDistrict}">${subDis.subDistrict}</option>`);
                    })
                }
            })
        });
        $("#Tahasils").change(function () {
            SelectedTah = $(this).val();
            $("#villages").html(`<option value="" selected disabled>Choose Village</option>`);
            data.filter((dist) => {
                if (dist.district == selectedDist) {
                    dist.subDistricts.filter((subDis) => {
                        if (subDis.subDistrict === SelectedTah) {
                            subDis.villages.forEach((village) => {
                                $("#villages").append(`
                                    <option value="${village}">${village}</option>
                                `);
                            })
                        }
                    })
                }
            })
        })
    })


}());

function convertDMS(coordinate) {
    const degrees = Math.floor(coordinate);
    const minutesAndSeconds = (coordinate - degrees) * 60;
    const minutes = Math.floor(minutesAndSeconds);
    const seconds = Math.round((minutesAndSeconds - minutes) * 60);

    return `${degrees}° ${minutes}' ${seconds}"`;
}



function mapCor(Coordinates) {

    const map = new google.maps.Map(document.getElementById('map'), {
        center: Coordinates,
        zoom: 8
    });

    const marker = new google.maps.Marker({
        map: map,
        position: map.getCenter(),
        draggable: true
    });

    // Add click event listener to get coordinates
    map.addListener('click', function (event) {
        const clickedLocation = event.latLng;
        // Update marker position
        marker.setPosition(clickedLocation);
        LAT_LNG.lat = clickedLocation.lat();
        LAT_LNG.lng = clickedLocation.lng();
        const latitudeDMS = convertDMS(clickedLocation.lat());
        const longitudeDMS = convertDMS(clickedLocation.lng());
        console.log(LAT_LNG)
        document.getElementById('addressCoordinates').value = `${latitudeDMS}N ${longitudeDMS}E`;


    });
};

var ArrayOfProducts = [];

function ClickToUplaodFiles(value, NAME) {
    if (value === 'uploadImageProduct') {
        const ref = firebase.storage().ref();
        const fileInput = document.getElementById("uploadImageProduct");
        const files = fileInput.files;

        if (files.length > 0) {
            // Array to store uploaded URLs
            const uploadedURLs = [];

            const uploadFile = (index) => {
                if (index < files.length) {
                    const file = files[index];

                    document.getElementById('previewImgPRODUCT').src = 'https://media3.giphy.com/media/NgEAblIYpqSlwpj15O/giphy.gif?cid=6c09b952zbqcynkyb8npq8cusnnsa5nr3e6e4ydfhhes2km2&ep=v1_stickers_related&rid=giphy.gif&ct=s';

                    const contentType = file.type;
                    if (contentType.startsWith("image/")) {
                        const name = file.name;
                        const metadata = {
                            contentType: contentType
                        };

                        const task = ref.child(`${NAME}/` + name).put(file, metadata);

                        task
                            .then(snapshot => snapshot.ref.getDownloadURL())
                            .then((url) => {
                                uploadedURLs.push(url);
                                ArrayOfProducts.push(url);

                                if (index === files.length - 1) {
                                    // Last file uploaded, trigger further actions
                                    document.getElementById('previewImgPRODUCT').src = 'https://cdn-icons-png.flaticon.com/512/126/126477.png';
                                    console.log("All files uploaded:", uploadedURLs);
                                }
                                uploadFile(index + 1);
                            }).then(() => {
                                $("#ProductImagePreviews").html('');
                                const renderImages = ArrayOfProducts.map((image, index) => {
                                    return `
                                        <div class="filterItem" style="display: inline-block; margin-right: 10px;">
                                            <div style="position: relative;text-align: end;">
                                                <button type="button" class="btn btn-close btn-sm bg-transparent"  onclick="clickToRemoveImages(${index})">
                                                    <i class="fa-solid fa-xmark text-center p-1 text-danger"></i>
                                                </button>
                                            </div>
                                            <img src="${image}"
                                                alt="profile"
                                                style="border-radius: 10px; width: 100px; height: 100px; object-fit: cover;"
                                                class="img-fluid" />
                                        </div>
                                        `;
                                }).join(' ');
                                $("#ProductImagePreviews").append(`
                                    ${renderImages}
                                `);

                            })
                            .catch((error) => {
                                swal(error.message);
                            });
                    } else {
                        swal("Please upload valid image or video files");
                    }
                }
            };

            // Start uploading files
            uploadFile(0);
        } else {
            swal("Please upload valid image or video files");
        }
    }

}


var UPDATEPRODUCTDOCID = '';

function EditProductInfo(id) {
    UPDATEPRODUCTDOCID = id;
    ArrayOfProducts = [];
    var personName = document.getElementById('personName');
    var personNumber = document.getElementById('personNumber');
    var ProductCategory = document.getElementById('ProductCategory');
    var ProductTitle = document.getElementById('ProductTitle');
    var Quantity = document.getElementById('Quantity');
    var Units = document.getElementById('Units');
    var ProductPrice = document.getElementById('ProductPrice');
    var ProductDiscount = document.getElementById('ProductDiscount');
    var Districts = document.getElementById('Districts');
    var Tahasils = document.getElementById('Tahasils');
    var villages = document.getElementById('villages');
    var PinCodeNumber = document.getElementById('PinCodeNumber');
    var ProductDesc = document.getElementById('ProductDesc');
    var addressCoordinates = document.getElementById('addressCoordinates');
    firebase.firestore().collection('ShopProducts').doc(UPDATEPRODUCTDOCID).get().then((doc) => {
        if (!doc.exists) {
            console.log("No Data Found");
        } else {
            console.log(DistrictsARRAY)


            $("#Tahasils").html(`<option value="" selected disabled>Choose Taluka</option>`);
            DistrictsARRAY.filter((dist) => {
                if (dist.district == doc.data().district) {
                    dist.subDistricts.forEach((subDis) => {
                        $("#Tahasils").append(`<option value="${subDis.subDistrict}">${subDis.subDistrict}</option>`);
                    })
                }
            })

            $("#villages").html(`<option value="" selected disabled>Choose Village</option>`);
            DistrictsARRAY.filter((dist) => {
                if (dist.district == doc.data().district) {
                    dist.subDistricts.filter((subDis) => {
                        if (subDis.subDistrict === doc.data().tahsil) {
                            subDis.villages.forEach((village) => {
                                $("#villages").append(`
                                    <option value="${village}">${village}</option>
                                `);
                            })
                        }
                    })
                }
            })

        }
    })

    firebase.firestore().collection('ShopProducts').doc(UPDATEPRODUCTDOCID).get().then((doc) => {
        if (!doc.exists) {
            console.log("No Data Found");
        } else {
            // console.log(DistrictsARRAY)

            personName.value = doc.data().contactPersonName;
            personNumber.value = doc.data().contactPersonNumber;
            ProductCategory.value = doc.data().category;
            ProductTitle.value = doc.data().title;
            Quantity.value = doc.data().quantity;
            Units.value = doc.data().unit;
            ProductPrice.value = doc.data().price;
            ProductDiscount.value = doc.data().discount;
            Districts.value = doc.data().district;
            Tahasils.value = doc.data().tahsil;
            villages.value = doc.data().village;
            PinCodeNumber.value = doc.data().pinCode;
            ProductDesc.value = doc.data().description;
            LAT_LNG = {
                lat: doc.data().latitude,
                lng: doc.data().longitude
            };
            mapCor(LAT_LNG)

            const latitudeDMS = convertDMS(doc.data().latitude);
            const longitudeDMS = convertDMS(doc.data().longitude);
            document.getElementById('addressCoordinates').value = `${latitudeDMS}N ${longitudeDMS}E`;
            ArrayOfProducts = doc.data().images
            $("#ProductImagePreviews").html('');
            const renderImages = ArrayOfProducts.map((image, index) => {
                return `
                    <div class="filterItem" style="display: inline-block; margin-right: 10px;">
                        <div style="position: relative;text-align: end;">
                            <button type="button" class="btn btn-close btn-sm bg-transparent"  onclick="clickToRemoveImages(${index})">
                                <i class="fa-solid fa-xmark text-center p-1 text-danger"></i>
                            </button>
                        </div>
                        <img src="${image}"
                            alt="profile"
                            style="border-radius: 10px; width: 100px; height: 100px; object-fit: cover;"
                            class="img-fluid" />
                    </div>
                    `;
            }).join(' ');
            $("#ProductImagePreviews").append(`
                ${renderImages}
            `);
        }
    })

}


function createKeywords(name) {
    const lowercaseName = name.toLowerCase();

    const nameArray = [];

    for (let i = 0; i < lowercaseName.length; i++) {
        let substring = '';
        for (let j = 0; j <= i; j++) {
            substring += lowercaseName[j];
        }
        nameArray.push(substring);
    }
    return nameArray;
}


function clickToRemoveImages(index) {
    ArrayOfProducts.splice(index, 1);
    $("#ProductImagePreviews").html('');
    const renderImages = ArrayOfProducts.map((image, index) => {
        return `
            <div class="filterItem" style="display: inline-block; margin-right: 10px;">
                <div style="position: relative;text-align: end;">
                    <button type="button" class="btn btn-close btn-sm bg-transparent" onclick="clickToRemoveImages(${index})">
                        <i class="fa-solid fa-xmark text-center p-1 text-danger"></i>
                    </button>
                </div>
                <img src="${image}"
                    alt="profile"
                    style="border-radius: 10px; width: 100px; height: 100px; object-fit: cover;"
                    class="img-fluid" />
            </div>
            `;
    }).join(' ');
    $("#ProductImagePreviews").append(`
        ${renderImages}
    `);

}

function ClickToUpdateProducts(id) {
    console.log(id);
    console.log(UPDATEPRODUCTDOCID)
    var personName = document.getElementById('personName');
    var personNumber = document.getElementById('personNumber');
    var ProductCategory = document.getElementById('ProductCategory');
    var ProductTitle = document.getElementById('ProductTitle');
    var Quantity = document.getElementById('Quantity');
    var Units = document.getElementById('Units');
    var ProductPrice = document.getElementById('ProductPrice');
    var ProductDiscount = document.getElementById('ProductDiscount');
    var Districts = document.getElementById('Districts');
    var Tahasils = document.getElementById('Tahasils');
    var villages = document.getElementById('villages');
    var PinCodeNumber = document.getElementById('PinCodeNumber');
    var ProductDesc = document.getElementById('ProductDesc');
    var addressCoordinates = document.getElementById('addressCoordinates');

    console.log(LAT_LNG)

    if (
        personName.value !== '' &&
        personNumber.value !== '' &&
        ProductCategory.value !== '' &&
        ProductTitle.value !== '' &&
        Quantity.value !== '' &&
        Units.value !== '' &&
        ProductPrice.value !== '' &&
        ProductDiscount.value !== '' &&
        Districts.value !== '' &&
        Tahasils.value !== '' &&
        villages.value !== '' &&
        PinCodeNumber.value !== '' &&
        addressCoordinates.value !== '' &&
        ArrayOfProducts.length !== 0
    ) {

        document.getElementById(id).innerHTML = '<i class="fa-solid fa-spinner fa-spin fa-lg text-white"></i>';

        const discountAmount = (ProductDiscount.value / 100) * ProductPrice.value;
        const discountedPrice = ProductPrice.value - discountAmount;

        const KEYWORDS = createKeywords(ProductTitle.value);
        console.log(KEYWORDS)
        firebase.firestore().collection('ShopProducts').doc(UPDATEPRODUCTDOCID).update({
            ownerId: UserDocID ? UserDocID : '',
            title: ProductTitle.value,
            category: ProductCategory.value,
            contactPersonName: personName.value,
            contactPersonNumber: personNumber.value,
            description: ProductDesc.value,
            discount: ProductDiscount.value,
            discountAmount: discountAmount.toFixed(2),
            discountPrice: discountedPrice.toFixed(2),
            images: ArrayOfProducts,
            price: ProductPrice.value,
            district: Districts.value,
            tahsil: Tahasils.value,
            village: villages.value,
            quantity: Number(Quantity.value),
            keywords: KEYWORDS,
            unit: Units.value,
            pinCode: PinCodeNumber.value,
            latitude: LAT_LNG.lat,
            longitude: LAT_LNG.lng,

        }).then(() => {
            swal("Successfully", "Data Uploaded Successfully...!", "success").then(() => {

                ProductCategory.value = '';
                ProductPrice.value = '';
                ProductDiscount.value = '';
                ProductDesc.value = '';
                personNumber.value = '';
                ProductTitle.value = '';
                personName.value = '';
                Quantity.value = '';
                Units.value = '';
                Districts.value = '';
                Tahasils.value = '';
                villages.value = '';
                PinCodeNumber.value = '';
                addressCoordinates.value = '';
                ArrayOfProducts = [];
                LAT_LNG = {};
                $("#ProductImagePreviews").html('');
                renderProducts()
                document.getElementById(id).innerHTML = 'Update';

                $(".bd-product-modal-lg").modal('hide');
                document.querySelectorAll('.modal-backdrop').forEach(function (element) {
                    element.classList.remove('modal-backdrop');
                });

            })
        })



    } else {
        if (personName.value === '') {
            swal("please Fill Person Name")
        }
        if (personNumber.value === '') {
            swal("please Fill ProductCategory")
        }
        if (ProductCategory.value === '') {
            swal("please Fill ProductCategory")
        }
        if (Quantity.value === '') {
            swal("please Fill Quantity")
        }
        if (Units.value === '') {
            swal("please Fill Units")
        }
        if (ProductPrice.value === '') {
            swal("please Fill ProductPrice")
        }
        if (ProductDiscount.value === '') {
            swal("please Fill ProductDiscount")
        }
        if (Districts.value === '') {
            swal("please Fill Districts")
        }
        if (Tahasils.value === '') {
            swal("please Fill Tahasils")
        }
        if (villages.value === '') {
            swal("please Fill villages")
        }
        if (PinCodeNumber.value === '') {
            swal("please Fill PinCodeNumber")
        }
        if (addressCoordinates.value === '') {
            swal("please Fill addressCoordinates")
        }
        if (ArrayOfProducts.length === 0) {
            swal("please Upload Product Images")
        }
    }


}

function DeleteProduct(id) {
    swal({
        title: "Are you sure?",
        text: "Do you want to Delete this data",
        icon: "warning",
        buttons: !0,
        dangerMode: !0
    }).then(n => {
        n && firebase.firestore().collection("ShopProducts").doc(id).delete().then(function () {

            document.getElementById(`${id}-parent`).remove();
            swal("Successfull", "Document Deleted ", "success")
        }).catch(function (e) {
            console.error("Error removing document: ", e)
        })
    })
}